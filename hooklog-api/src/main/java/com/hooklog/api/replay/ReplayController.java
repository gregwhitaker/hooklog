package com.hooklog.api.replay;

import com.hooklog.api.replay.ReplayDtos.ReplayRequest;
import com.hooklog.api.replay.ReplayDtos.ReplayResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ReplayController {
    private final ReplayService service;

    public ReplayController(ReplayService service) {
        this.service = service;
    }

    @PostMapping("/requests/{requestId}/replays")
    ReplayResponse replay(@PathVariable String requestId, @Valid @RequestBody ReplayRequest request) {
        return service.replay(requestId, request);
    }

    @GetMapping("/replays/{replayId}")
    ReplayResponse get(@PathVariable String replayId) {
        return service.get(replayId);
    }
}
