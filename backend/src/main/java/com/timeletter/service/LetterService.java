package com.timeletter.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.timeletter.crypto.AesEncryptionService;
import com.timeletter.domain.LetterStatus;
import com.timeletter.domain.SealType;
import com.timeletter.entity.Letter;
import com.timeletter.repository.GardenPlantRepository;
import com.timeletter.repository.LetterRepository;
import com.timeletter.support.SealCodeGenerator;
import com.timeletter.web.dto.CreateLetterRequest;
import com.timeletter.web.error.BusinessException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LetterService {

    private final LetterRepository letterRepository;
    private final GardenPlantRepository gardenPlantRepository;
    private final GardenService gardenService;
    private final AesEncryptionService aes;
    private final ObjectMapper objectMapper;
    private final OssStubService ossStubService;

    @Transactional
    public Map<String, Object> createLetter(CreateLetterRequest req, Long userId) {
        SealType st = SealCodeGenerator.parseSealType(req.sealType());
        Instant sealTime = Instant.parse(req.sealTime());
        validateSeal(st, sealTime, req.customDays());

        String sealCode;
        int guard = 0;
        do {
            sealCode =
                    SealCodeGenerator.generate(
                            java.time.LocalDate.now(ZoneId.of("Asia/Shanghai")));
            if (guard++ > 30) {
                throw new BusinessException(500, "封存编号生成失败");
            }
        } while (letterRepository.existsBySealCode(sealCode));

        String encContent = aes.encrypt(req.contentText());
        String imagesJson;
        try {
            imagesJson =
                    objectMapper.writeValueAsString(
                            req.images() == null ? List.of() : req.images());
        } catch (JsonProcessingException e) {
            throw new BusinessException(400, "images 须为 JSON 数组");
        }
        String encImages = aes.encrypt(imagesJson);

        String recipient = normalizeRecipientType(req.recipientType());
        String motto = normalizeWallpaperMotto(req.wallpaperMotto());

        Letter letter =
                Letter.builder()
                        .userId(userId)
                        .contentText(encContent)
                        .images(encImages)
                        .sealTime(sealTime)
                        .sealType(st)
                        .customDays(req.customDays())
                        .skinType(req.skinType())
                        .recipientType(recipient)
                        .wallpaperMotto(motto)
                        .sealCode(sealCode)
                        .status(LetterStatus.SEALED)
                        .earlyUnsealAllowed(false)
                        .expiryReminderSent(false)
                        .createdAt(Instant.now())
                        .build();
        letter = letterRepository.save(letter);
        gardenService.attachSeedForLetter(letter);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("sealCode", sealCode);
        res.put("letterId", letter.getId());
        res.put("sealTime", letter.getSealTime().toString());
        res.put("createdAt", letter.getCreatedAt().toString());
        res.put("recipientType", letter.getRecipientType());
        res.put("wallpaperMotto", letter.getWallpaperMotto());
        return res;
    }

    private static String normalizeRecipientType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "SELF";
        }
        String u = raw.trim().toUpperCase();
        if (!u.equals("SELF") && !u.equals("OTHER")) {
            throw new BusinessException(400, "recipientType 须为 SELF 或 OTHER");
        }
        return u;
    }

    private static String normalizeWallpaperMotto(String raw) {
        if (raw == null) {
            return null;
        }
        String t = raw.trim();
        if (t.isEmpty()) {
            return null;
        }
        if (t.length() > 120) {
            return t.substring(0, 120);
        }
        return t;
    }

    private void validateSeal(SealType st, Instant sealTime, Integer customDays) {
        if (st == SealType.CUSTOM && (customDays == null || customDays < 1)) {
            throw new BusinessException(400, "CUSTOM 需提供有效的 customDays");
        }
        if (st == SealType.FOREVER && sealTime.isBefore(Instant.now())) {
            throw new BusinessException(400, "永久封存解封时间应足够靠后");
        }
    }

    public List<MyLetterDto> myLetters(Long userId) {
        return letterRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toMyLetterDto)
                .toList();
    }

    private MyLetterDto toMyLetterDto(Letter l) {
        Instant now = Instant.now();
        boolean unsealed = l.getStatus() == LetterStatus.UNSEALED;
        boolean locked =
                !unsealed && l.getStatus() == LetterStatus.SEALED && now.isBefore(l.getSealTime());
        String displayStatus = unsealed ? "已解封" : locked ? "上锁" : "可解封";
        return new MyLetterDto(
                l.getId(),
                l.getSealCode(),
                l.getStatus().name(),
                displayStatus,
                l.getSealTime(),
                l.getSkinType() != null ? l.getSkinType() : "",
                unsealed,
                true);
    }

    public record MyLetterDto(
            Long id,
            String sealCode,
            String status,
            String displayStatus,
            Instant sealTime,
            String skinType,
            boolean unsealed,
            boolean contentEncrypted) {}

    @Transactional
    public UnsealResponse unseal(Long letterId, Long userId, Boolean acknowledgeEarlyUnlock) {
        Letter l =
                letterRepository
                        .findById(letterId)
                        .orElseThrow(() -> new BusinessException(404, "信件不存在"));
        if (!l.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作该信件");
        }
        Instant now = Instant.now();
        if (l.getStatus() == LetterStatus.UNSEALED) {
            return decryptLetter(l);
        }
        boolean ack = Boolean.TRUE.equals(acknowledgeEarlyUnlock);
        if (now.isBefore(l.getSealTime())) {
            if (!ack) {
                throw new BusinessException(
                        400,
                        "未到解封时间：请在请求体中传 early=true 或 acknowledgeEarlyUnlock=true 以确认提前拆开");
            }
        }
        UnsealResponse resp = decryptLetter(l);
        l.setStatus(LetterStatus.UNSEALED);
        l.setUnsealedAt(now);
        letterRepository.save(l);
        return resp;
    }

    public UnsealResponse decryptLetter(Letter l) {
        String plainText = aes.decrypt(l.getContentText());
        String imgsJson = aes.decrypt(l.getImages());
        List<String> imgs;
        try {
            imgs = objectMapper.readValue(imgsJson, new TypeReference<>() {});
        } catch (Exception e) {
            imgs = List.of();
        }
        return new UnsealResponse(plainText, imgs);
    }

    public record UnsealResponse(String contentText, List<String> images) {}

    @Transactional
    public void destroy(Long letterId, Long userId) {
        Letter l =
                letterRepository
                        .findById(letterId)
                        .orElseThrow(() -> new BusinessException(404, "信件不存在"));
        if (!l.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        try {
            String imgsJson = aes.decrypt(l.getImages());
            List<String> urls = objectMapper.readValue(imgsJson, new TypeReference<>() {});
            ossStubService.deleteRemoteImages(urls);
        } catch (Exception e) {
            log.warn("OSS 删除跳过: {}", e.getMessage());
        }
        gardenPlantRepository.deleteByLetterId(l.getId());
        letterRepository.delete(l);
    }

    @Transactional
    public Instant renew(Long letterId, int additionalDays, Long userId) {
        if (additionalDays <= 0) {
            throw new BusinessException(400, "续封天数必须大于 0");
        }
        Letter l =
                letterRepository
                        .findById(letterId)
                        .orElseThrow(() -> new BusinessException(404, "信件不存在"));
        if (!l.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (l.getStatus() != LetterStatus.SEALED) {
            throw new BusinessException(400, "仅封存中的信件可续封");
        }
        Instant base =
                l.getSealTime().isAfter(Instant.now()) ? l.getSealTime() : Instant.now();
        Instant newSeal = base.plus(additionalDays, ChronoUnit.DAYS);
        l.setSealTime(newSeal);
        letterRepository.save(l);
        return newSeal;
    }

    /**
     * 已拆开（UNSEALED）的信件重新封存为上锁状态，需指定新的解封时间。
     */
    @Transactional
    public Map<String, Object> reseal(Long letterId, String sealTimeIso, Long userId) {
        final Instant newSealTime;
        try {
            newSealTime = Instant.parse(sealTimeIso);
        } catch (DateTimeParseException e) {
            throw new BusinessException(400, "sealTime 须为合法 ISO-8601 时间");
        }
        Letter l =
                letterRepository
                        .findById(letterId)
                        .orElseThrow(() -> new BusinessException(404, "信件不存在"));
        if (!l.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作该信件");
        }
        if (l.getStatus() != LetterStatus.UNSEALED) {
            throw new BusinessException(400, "仅已拆开的信件可再次封存");
        }
        Instant now = Instant.now();
        if (!newSealTime.isAfter(now.plusSeconds(60))) {
            throw new BusinessException(400, "新的收信时间须晚于此刻至少一分钟");
        }
        if (l.getSealType() == SealType.CUSTOM) {
            l.setCustomDays(computeCustomDaysTo(newSealTime));
        }
        validateSeal(l.getSealType(), newSealTime, l.getCustomDays());
        l.setStatus(LetterStatus.SEALED);
        l.setSealTime(newSealTime);
        l.setUnsealedAt(null);
        l.setEarlyUnsealAllowed(false);
        l.setExpiryReminderSent(false);
        letterRepository.save(l);
        return Map.of("sealTime", newSealTime.toString());
    }

    private static int computeCustomDaysTo(Instant sealTime) {
        long ms = sealTime.toEpochMilli() - Instant.now().toEpochMilli();
        return (int) Math.max(1, (int) Math.ceil(ms / 86400000.0));
    }

    public List<MyLetterDto> expiringSoon(Long userId) {
        Instant now = Instant.now();
        Instant until = now.plus(3, ChronoUnit.DAYS);
        return letterRepository
                .findByUserIdAndStatusAndSealTimeBetweenOrderBySealTimeAsc(
                        userId, LetterStatus.SEALED, now, until)
                .stream()
                .map(this::toMyLetterDto)
                .toList();
    }
}
