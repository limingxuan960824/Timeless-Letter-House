package com.timeletter.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String phone,
        @NotBlank @Size(min = 6, max = 64, message = "密码长度需在 6~64 位之间") String password) {}
