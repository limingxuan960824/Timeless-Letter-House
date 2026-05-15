package com.timeletter.service;

import com.timeletter.domain.LetterStatus;
import com.timeletter.entity.GardenPlant;
import com.timeletter.entity.Letter;
import com.timeletter.repository.GardenPlantRepository;
import com.timeletter.repository.LetterRepository;
import com.timeletter.web.error.BusinessException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GardenService {

    private final GardenPlantRepository gardenPlantRepository;
    private final LetterRepository letterRepository;

    public static String classifyPlantType(int growthDays) {
        if (growthDays < 7) {
            return "seed";
        }
        if (growthDays < 30) {
            return "sprout";
        }
        if (growthDays < 90) {
            return "flower";
        }
        return "tree";
    }

    public static int growthDaysFor(Letter letter) {
        if (letter.getStatus() != LetterStatus.SEALED) {
            return 0;
        }
        long d = ChronoUnit.DAYS.between(letter.getCreatedAt(), Instant.now());
        return (int) Math.min(365, Math.max(0, d));
    }

    @Transactional
    public void attachSeedForLetter(Letter letter) {
        int growth = growthDaysFor(letter);
        GardenPlant p =
                GardenPlant.builder()
                        .userId(letter.getUserId())
                        .letterId(letter.getId())
                        .plantType(classifyPlantType(growth))
                        .growthValue(growth)
                        .lastGrowthTime(Instant.now())
                        .build();
        gardenPlantRepository.save(p);
    }

    @Transactional
    public void refreshAllPlants() {
        Instant now = Instant.now();
        for (GardenPlant p : gardenPlantRepository.findAll()) {
            letterRepository
                    .findById(p.getLetterId())
                    .ifPresent(
                            letter -> {
                                if (letter.getStatus() != LetterStatus.SEALED) {
                                    return;
                                }
                                int growth = growthDaysFor(letter);
                                p.setGrowthValue(growth);
                                p.setPlantType(classifyPlantType(growth));
                                p.setLastGrowthTime(now);
                                gardenPlantRepository.save(p);
                            });
        }
    }

    public List<Map<String, Object>> myPlants(Long userId) {
        return gardenPlantRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(
                        p -> {
                            Letter l =
                                    letterRepository
                                            .findById(p.getLetterId())
                                            .orElse(null);
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("id", p.getId());
                            m.put("letterId", p.getLetterId());
                            m.put("plantType", p.getPlantType());
                            m.put("growthValue", p.getGrowthValue());
                            m.put(
                                    "lastGrowthTime",
                                    p.getLastGrowthTime() != null
                                            ? p.getLastGrowthTime().toString()
                                            : null);
                            m.put("sealCode", l != null ? l.getSealCode() : null);
                            m.put("letterStatus", l != null ? l.getStatus().name() : null);
                            return m;
                        })
                .toList();
    }

    public Map<String, Object> plantDetail(Long letterId, Long userId) {
        Letter letter =
                letterRepository
                        .findById(letterId)
                        .orElseThrow(() -> new BusinessException(404, "信件不存在"));
        if (!letter.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权查看");
        }
        GardenPlant p =
                gardenPlantRepository
                        .findByLetterId(letterId)
                        .orElseThrow(() -> new BusinessException(404, "尚未生成花园记录"));
        int days = growthDaysFor(letter);
        String level =
                switch (p.getPlantType()) {
                    case "tree" -> "林木";
                    case "flower" -> "繁花";
                    case "sprout" -> "新芽";
                    default -> "种子";
                };
        return Map.of(
                "letterId",
                letterId,
                "sealCode",
                letter.getSealCode(),
                "plantType",
                p.getPlantType(),
                "growthValue",
                p.getGrowthValue(),
                "sealedDays",
                days,
                "levelLabel",
                level,
                "hint",
                "信件正文仍加密存储，此处仅展示封存时光");
    }
}
