package com.hooklog.api.capture;

import com.fasterxml.jackson.databind.JsonNode;
import com.hooklog.api.replay.ReplayDtos.ReplayResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class CaptureDtos {
    private CaptureDtos() {
    }

    public record CaptureAck(boolean ok, String requestUid, Instant receivedAt) {
    }

    public record RequestListResponse(List<RequestSummaryResponse> items, String nextCursor) {
    }

    public record RequestSummaryResponse(
            String id,
            String requestUid,
            Instant receivedAt,
            String method,
            String path,
            String contentType,
            int bodySizeBytes,
            String userAgent,
            Map<String, Object> summary
    ) {
    }

    public record RequestDetailResponse(
            String id,
            String requestUid,
            Instant receivedAt,
            String method,
            String scheme,
            String host,
            String path,
            String queryString,
            JsonNode queryParams,
            JsonNode headers,
            String contentType,
            int bodySizeBytes,
            String bodyText,
            String bodyPreviewType,
            String remoteIp,
            String userAgent,
            List<ReplayResponse> replays
    ) {
    }
}
