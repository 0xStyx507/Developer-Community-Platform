package com.community.platform.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api.security")
/** Validates security settings at startup instead of allowing an unsafe application state. */
public record SecurityProperties(
        String secret,
        String issuer,
        long accessTokenTtlSeconds,
        long refreshTokenTtlSeconds,
        boolean refreshCookieSecure
) {
    public SecurityProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 characters");
        }
        if (issuer == null || issuer.isBlank()) {
            throw new IllegalStateException("JWT_ISSUER must not be blank");
        }
        if (accessTokenTtlSeconds <= 0 || refreshTokenTtlSeconds <= 0) {
            throw new IllegalStateException("JWT token TTL values must be positive");
        }
    }
}
