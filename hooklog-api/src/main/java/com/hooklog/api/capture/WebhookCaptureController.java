package com.hooklog.api.capture;

import com.hooklog.api.capture.CaptureDtos.CaptureAck;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class WebhookCaptureController {
    private final CaptureService captureService;

    public WebhookCaptureController(CaptureService captureService) {
        this.captureService = captureService;
    }

    @RequestMapping(path = {"/hook/{publicId}", "/hook/{publicId}/**"}, produces = MediaType.APPLICATION_JSON_VALUE)
    CaptureAck capture(@PathVariable String publicId, HttpServletRequest request) throws IOException {
        return captureService.capture(publicId, request);
    }
}
