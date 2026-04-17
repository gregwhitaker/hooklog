package com.hooklog.api.capture;

import com.hooklog.api.capture.CaptureDtos.RequestDetailResponse;
import com.hooklog.api.capture.CaptureDtos.RequestListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class RequestController {
    private final CaptureService captureService;

    public RequestController(CaptureService captureService) {
        this.captureService = captureService;
    }

    @GetMapping("/endpoints/{publicId}/requests")
    RequestListResponse list(
            @PathVariable String publicId,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) String q
    ) {
        return captureService.list(publicId, limit, method, q);
    }

    @GetMapping("/requests/{requestId}")
    RequestDetailResponse get(@PathVariable String requestId) {
        return captureService.get(requestId);
    }
}
