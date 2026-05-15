package com.timeletter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResealRequest(@NotNull Long letterId, @NotBlank String sealTime) {}
