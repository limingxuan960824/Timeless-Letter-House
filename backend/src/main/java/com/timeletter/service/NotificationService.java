package com.timeletter.service;

import com.timeletter.entity.AppNotification;
import com.timeletter.repository.AppNotificationRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final AppNotificationRepository appNotificationRepository;

    public void notifyUser(Long userId, Long letterId, String type, String title, String body) {
        AppNotification n =
                AppNotification.builder()
                        .userId(userId)
                        .letterId(letterId)
                        .type(type)
                        .title(title)
                        .body(body)
                        .createdAt(Instant.now())
                        .build();
        appNotificationRepository.save(n);
    }
}
