package com.hooklog.api.replay;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hooklog.api.common.error.BadRequestException;
import com.hooklog.api.config.HooklogProperties;
import org.junit.jupiter.api.Test;

class ReplaySecurityValidatorTest {
    private final ReplaySecurityValidator validator = new ReplaySecurityValidator(
            new HooklogProperties("http://localhost:8080", 7, 1048576, 10000, false)
    );

    @Test
    void shouldRejectReplayToLocalhost() {
        assertThrows(BadRequestException.class, () -> validator.validate("http://localhost:8080/test"));
        assertThrows(BadRequestException.class, () -> validator.validate("http://127.0.0.1/test"));
    }

    @Test
    void shouldAcceptPublicHttpsTarget() {
        assertDoesNotThrow(() -> validator.validate("https://example.com/webhook"));
    }
}
