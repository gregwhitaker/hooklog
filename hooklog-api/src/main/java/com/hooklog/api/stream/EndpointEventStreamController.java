package com.hooklog.api.stream;

import com.hooklog.api.endpoint.EndpointService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/endpoints/{publicId}/events")
public class EndpointEventStreamController {
    private final EndpointService endpointService;
    private final SseBroker broker;

    public EndpointEventStreamController(EndpointService endpointService, SseBroker broker) {
        this.endpointService = endpointService;
        this.broker = broker;
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    SseEmitter events(@PathVariable String publicId) {
        endpointService.activeEntity(publicId);
        return broker.subscribe(publicId);
    }
}
