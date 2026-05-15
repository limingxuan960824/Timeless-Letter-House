package com.timeletter.service;

import com.timeletter.domain.LetterStatus;
import com.timeletter.entity.AppUser;
import com.timeletter.entity.Letter;
import com.timeletter.repository.AppUserRepository;
import com.timeletter.repository.LetterRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final LetterRepository letterRepository;
    private final AppUserRepository appUserRepository;

    public List<Map<String, Object>> listUsers() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (AppUser u : appUserRepository.findAll()) {
            out.add(
                    Map.of(
                            "userId",
                            u.getId(),
                            "phone",
                            u.getPhone(),
                            "createdAt",
                            u.getCreatedAt()));
        }
        return out;
    }

    public List<Map<String, Object>> encryptedLetterVault() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Letter l : letterRepository.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("letterId", l.getId());
            row.put("userId", l.getUserId());
            row.put("sealCode", l.getSealCode());
            row.put("status", l.getStatus().name());
            row.put("sealTime", l.getSealTime());
            row.put("createdAt", l.getCreatedAt());
            row.put("recipientType", l.getRecipientType() != null ? l.getRecipientType() : "SELF");
            row.put("wallpaperMotto", l.getWallpaperMotto());
            row.put("contentEncrypted", true);
            row.put("hint", "内容已加密，后台不可查看明文");
            out.add(row);
        }
        return out;
    }

    public List<Map<String, Object>> expiringOrdersNext7Days() {
        Instant from = Instant.now();
        Instant to = from.plus(7, ChronoUnit.DAYS);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Letter l : letterRepository.findSealedExpiringBetween(from, to)) {
            if (l.getStatus() != LetterStatus.SEALED) {
                continue;
            }
            AppUser u = appUserRepository.findById(l.getUserId()).orElse(null);
            out.add(
                    Map.of(
                            "letterId",
                            l.getId(),
                            "userId",
                            l.getUserId(),
                            "phone",
                            u != null ? u.getPhone() : null,
                            "sealCode",
                            l.getSealCode(),
                            "sealTime",
                            l.getSealTime()));
        }
        return out;
    }
}
