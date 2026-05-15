package com.timeletter.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RenewRequest(@NotNull Long letterId, @NotNull @Min(1) Integer additionalDays) {}
