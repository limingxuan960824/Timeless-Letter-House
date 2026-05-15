package com.timeletter.web.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record CreateLetterRequest(
        @NotBlank String contentText,
        List<String> images,
        @NotBlank String sealTime,
        @NotBlank String sealType,
        Integer customDays,
        String skinType,
        String recipientType,
        String wallpaperMotto) {}
