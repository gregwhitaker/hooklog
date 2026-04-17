package com.hooklog.api.capture;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class RequestNormalizationServiceTest {
    private final RequestNormalizationService service = new RequestNormalizationService(new ObjectMapper());

    @Test
    void shouldDetectJsonPreview() {
        assertThat(service.bodyPreviewType("application/json", "{\"id\":\"evt_123\"}")).isEqualTo("json");
    }

    @Test
    void shouldExtractSubpath() {
        assertThat(service.extractSubpath("/hook/hk_abc/foo/bar", "hk_abc", "")).isEqualTo("/foo/bar");
        assertThat(service.extractSubpath("/hook/hk_abc", "hk_abc", "")).isEqualTo("/");
    }
}
