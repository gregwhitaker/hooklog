package com.hooklog.api.replay;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class ReplayDtos {
    private ReplayDtos() {
    }

    public record ReplayRequest(
            @NotBlank String targetUrl,
            boolean includeOriginalHeaders
    ) {
    }

    public record ReplayResponse(
            String id,
            Instant replayedAt,
            String targetUrl,
            boolean includedOriginalHeaders,
            JsonNode requestHeaders,
            Integer responseStatus,
            JsonNode responseHeaders,
            String responseBodyText,
            boolean responseBodyTruncated,
            Integer durationMs,
            boolean success,
            String errorMessage
    ) {
    }
}
