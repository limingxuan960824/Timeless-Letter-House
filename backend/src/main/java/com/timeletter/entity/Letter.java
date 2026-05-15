package com.timeletter.entity;

import com.timeletter.domain.LetterStatus;
import com.timeletter.domain.SealType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "letter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Letter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "content_text", nullable = false, columnDefinition = "TEXT")
    private String contentText;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String images;

    @Column(name = "seal_time", nullable = false)
    private Instant sealTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "seal_type", nullable = false, length = 20)
    private SealType sealType;

    @Column(name = "custom_days")
    private Integer customDays;

    @Column(name = "skin_type", length = 50)
    private String skinType;

    /** SELF = 寄给未来的自己, OTHER = 寄给他人 */
    @Column(name = "recipient_type", length = 16)
    private String recipientType;

    /** 用户为倒计时壁纸填写的小文案；可为空，客户端可随机展示 */
    @Column(name = "wallpaper_motto", length = 128)
    private String wallpaperMotto;

    @Column(name = "seal_code", nullable = false, unique = true, length = 32)
    private String sealCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32, columnDefinition = "VARCHAR(32)")
    private LetterStatus status;

    @Column(name = "early_unseal_allowed", nullable = false)
    @Builder.Default
    private boolean earlyUnsealAllowed = false;

    @Column(name = "expiry_reminder_sent", nullable = false)
    @Builder.Default
    private boolean expiryReminderSent = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "unsealed_at")
    private Instant unsealedAt;
}
