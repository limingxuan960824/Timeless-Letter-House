package com.timeletter.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;

public record UnsealRequest(
        @NotNull @JsonAlias("letter_id") Long letterId,
        /** 确认提前拆开；未传视为 false */
        @JsonAlias("acknowledge_early_unlock") Boolean acknowledgeEarlyUnlock,
        /**
         * 极简提前拆开标记，传 true 时与 acknowledgeEarlyUnlock=true 等价（避免长字段名绑定问题）。
         */
        @JsonAlias("early_unlock") Boolean early) {}
