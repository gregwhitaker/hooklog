package com.hooklog.api.endpoint;

import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class EndpointDtos {
    private EndpointDtos() {
    }

    public record CreateEndpointRequest(@Size(max = 255) String name) {
    }

    public record UpdateEndpointRequest(@Size(max = 255) String name) {
    }

    public record EndpointResponse(
            String id,
            String publicId,
            String name,
            String webhookUrl,
            Instant createdAt,
            Instant deletedAt,
            long requestCount,
            Instant lastRequestAt
    ) {
    }
}
