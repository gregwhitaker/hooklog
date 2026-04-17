package com.hooklog.api.replay;

import com.hooklog.api.replay.ReplayDtos.ReplayResponse;
import org.springframework.stereotype.Component;

@Component
public class ReplayMapper {
    public ReplayResponse toResponse(ReplayEntity replay) {
        return new ReplayResponse(
                replay.getId(),
                replay.getReplayedAt(),
                replay.getTargetUrl(),
                replay.isIncludedOriginalHeaders(),
                replay.getRequestHeadersJson(),
                replay.getResponseStatus(),
                replay.getResponseHeadersJson(),
                replay.getResponseBodyText(),
                replay.isResponseBodyTruncated(),
                replay.getDurationMs(),
                replay.isSuccess(),
                replay.getErrorMessage()
        );
    }
}
