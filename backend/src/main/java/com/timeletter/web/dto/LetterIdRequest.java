package com.timeletter.web.dto;

import jakarta.validation.constraints.NotNull;

public record LetterIdRequest(@NotNull Long letterId) {}
