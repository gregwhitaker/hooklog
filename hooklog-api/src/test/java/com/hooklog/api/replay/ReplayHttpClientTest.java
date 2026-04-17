package com.hooklog.api.replay;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hooklog.api.capture.CapturedRequestEntity;
import com.hooklog.api.config.HooklogProperties;
import org.junit.jupiter.api.Test;

class ReplayHttpClientTest {
    @Test
    void shouldFilterHopByHopHeaders() {
        ObjectMapper objectMapper = new ObjectMapper();
        ReplayHttpClient client = new ReplayHttpClient(
                new HooklogProperties("http://localhost:8080", 7, 1048576, 10000, true),
                objectMapper
        );
        CapturedRequestEntity captured = new CapturedRequestEntity();
        captured.setHeadersJson(objectMapper.valueToTree(java.util.Map.of(
                "host", java.util.List.of("example.test"),
                "content-length", java.util.List.of("12"),
                "x-test", java.util.List.of("hello")
        )));

        var headers = client.outboundHeaders(captured, true);

        assertThat(headers).doesNotContainKeys("host", "content-length");
        assertThat(headers).containsEntry("x-test", java.util.List.of("hello"));
    }
}
