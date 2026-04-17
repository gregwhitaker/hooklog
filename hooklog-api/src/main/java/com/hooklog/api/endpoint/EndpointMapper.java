package com.hooklog.api.endpoint;

import com.hooklog.api.config.HooklogProperties;
import com.hooklog.api.endpoint.EndpointDtos.EndpointResponse;
import org.springframework.stereotype.Component;

@Component
public class EndpointMapper {
    private final HooklogProperties properties;

    public EndpointMapper(HooklogProperties properties) {
        this.properties = properties;
    }

    public EndpointResponse toResponse(EndpointEntity endpoint) {
        return new EndpointResponse(
                endpoint.getId(),
                endpoint.getPublicId(),
                endpoint.getName(),
                properties.baseUrl().replaceAll("/+$", "") + "/hook/" + endpoint.getPublicId(),
                endpoint.getCreatedAt(),
                endpoint.getDeletedAt(),
                endpoint.getRequestCount(),
                endpoint.getLastRequestAt()
        );
    }
}
