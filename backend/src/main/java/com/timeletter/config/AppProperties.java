package com.timeletter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Aes aes = new Aes();
    private Admin admin = new Admin();

    @Data
    public static class Jwt {
        private String secret;
        private int expirationDays = 7;
    }

    @Data
    public static class Aes {
        /** UTF-8 string, will be normalized to 32 bytes for AES-256 */
        private String key;
    }

    @Data
    public static class Admin {
        private String apiToken;
    }
}
