package com.timeletter.schedule;

import com.timeletter.domain.LetterStatus;
import com.timeletter.entity.Letter;
import com.timeletter.repository.LetterRepository;
import com.timeletter.service.NotificationService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiryReminderScheduler {

    private final LetterRepository letterRepository;
    private final NotificationService notificationService;

    /** 每天 8:00 扫描未来 3 天内到期的封存信件 */
    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void remindExpiringLetters() {
        Instant from = Instant.now();
        Instant to = from.plus(3, ChronoUnit.DAYS);
        List<Letter> letters =
                letterRepository.findSealedExpiringBetween(from, to).stream()
                        .filter(l -> l.getStatus() == LetterStatus.SEALED)
                        .toList();
        for (Letter l : letters) {
            if (l.isExpiryReminderSent()) {
                continue;
            }
            l.setEarlyUnsealAllowed(true);
            l.setExpiryReminderSent(true);
            letterRepository.save(l);
            notificationService.notifyUser(
                    l.getUserId(),
                    l.getId(),
                    "EXPIRING_SOON",
                    "封存即将到期",
                    "您有一封信将在 3 天内到达解封日，可选择提前拆开或等待到期。");
            log.info("Expiry reminder for letter {}", l.getId());
        }
    }
}
