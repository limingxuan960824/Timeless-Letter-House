package com.timeletter.support;

import com.timeletter.domain.SealType;
import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class SealCodeGenerator {

    private static final String ALNUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private SealCodeGenerator() {}

    public static String randomSuffix(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(ALNUM.charAt(RANDOM.nextInt(ALNUM.length())));
        }
        return sb.toString();
    }

    public static String generate(java.time.LocalDate date) {
        String d = date.format(DateTimeFormatter.BASIC_ISO_DATE);
        return "TS" + d + randomSuffix(6);
    }

    public static SealType parseSealType(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("sealType 不能为空");
        }
        String s = raw.trim().toUpperCase(Locale.ROOT);
        return switch (s) {
            case "3M", "THREE_M" -> SealType.THREE_M;
            case "1Y", "ONE_Y", "ONE_YEAR" -> SealType.ONE_Y;
            case "FOREVER", "PERM" -> SealType.FOREVER;
            case "CUSTOM" -> SealType.CUSTOM;
            default -> throw new IllegalArgumentException("不支持的 sealType: " + raw);
        };
    }
}
