package com.hooklog.api.capture;

import com.hooklog.api.capture.CaptureDtos.RequestDetailResponse;
import com.hooklog.api.capture.CaptureDtos.RequestSummaryResponse;
import com.hooklog.api.replay.ReplayMapper;
import com.hooklog.api.replay.ReplayRepository;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class CaptureMapper {
    private final RequestNormalizationService normalization;
    private final ReplayRepository replayRepository;
    private final ReplayMapper replayMapper;

    public CaptureMapper(RequestNormalizationService normalization, ReplayRepository replayRepository, ReplayMapper replayMapper) {
        this.normalization = normalization;
        this.replayRepository = replayRepository;
        this.replayMapper = replayMapper;
    }

    public RequestSummaryResponse toSummary(CapturedRequestEntity request) {
        return new RequestSummaryResponse(
                request.getId(),
                request.getRequestUid(),
                request.getReceivedAt(),
                request.getMethod(),
                request.getPath(),
                request.getContentType(),
                request.getBodySizeBytes(),
                request.getUserAgent(),
                normalization.summary(request)
        );
    }

    public RequestDetailResponse toDetail(CapturedRequestEntity request) {
        return new RequestDetailResponse(
                request.getId(),
                request.getRequestUid(),
                request.getReceivedAt(),
                request.getMethod(),
                request.getScheme(),
                request.getHost(),
                request.getPath(),
                request.getQueryString(),
                request.getQueryParamsJson(),
                request.getHeadersJson(),
                request.getContentType(),
                request.getBodySizeBytes(),
                request.getBodyText(),
                normalization.bodyPreviewType(request.getContentType(), request.getBodyText()),
                request.getRemoteIp(),
                request.getUserAgent(),
                replayRepository.findByCapturedRequestIdOrderByReplayedAtDesc(request.getId()).stream()
                        .map(replayMapper::toResponse)
                        .toList()
        );
    }
}
