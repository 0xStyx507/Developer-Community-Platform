package com.community.platform.infrastructure.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityPropertiesTest {

    @Test
    void acceptsSecureConfiguration() {
        assertDoesNotThrow(() -> new SecurityProperties(
                "a-secure-test-secret-with-more-than-32-chars",
                "developer-community-platform",
                900,
                604800,
                false));
    }

    @Test
    void rejectsShortSecrets() {
        assertThrows(IllegalStateException.class, () -> new SecurityProperties(
                "too-short",
                "developer-community-platform",
                900,
                604800,
                false));
    }
}
