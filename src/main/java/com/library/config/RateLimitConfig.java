package com.library.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitConfig {

    private LoginConfig login = new LoginConfig();
    private RegisterConfig register = new RegisterConfig();

    @Data
    public static class LoginConfig {
        private Integer maxAttempts = 5;
        private Long lockDuration = 900L;
        private Long timeWindow = 300L;
    }

    @Data
    public static class RegisterConfig {
        private Integer maxAttempts = 10;
        private Long timeWindow = 60L;
    }
}
