package com.hooklog.api.replay;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hooklog.api.capture.CaptureService;
import com.hooklog.api.capture.CapturedRequestEntity;
import com.hooklog.api.common.error.NotFoundException;
import com.hooklog.api.common.ids.IdGenerator;
import com.hooklog.api.replay.ReplayDtos.ReplayRequest;
import com.hooklog.api.replay.ReplayDtos.ReplayResponse;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReplayService {
    private static final Logger log = LoggerFactory.getLogger(ReplayService.class);
    private final CaptureService captureService;
    private final ReplayRepository repository;
    private final ReplayMapper mapper;
    private final ReplaySecurityValidator validator;
    private final ReplayHttpClient httpClient;
    private final IdGenerator ids;
    private final Clock clock;
    private final ObjectMapper objectMapper;

    public ReplayService(
            CaptureService captureService,
            ReplayRepository repository,
            ReplayMapper mapper,
            ReplaySecurityValidator validator,
            ReplayHttpClient httpClient,
            IdGenerator ids,
            Clock clock,
            ObjectMapper objectMapper
    ) {
        this.captureService = captureService;
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
        this.httpClient = httpClient;
        this.ids = ids;
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ReplayResponse replay(String requestId, ReplayRequest request) {
        CapturedRequestEntity captured = captureService.entity(requestId);
        URI targetUri = validator.validate(request.targetUrl());
        ReplayEntity replay = baseReplay(captured, targetUri, request.includeOriginalHeaders());
        log.info("replay started requestUid={} targetUrl={}", captured.getRequestUid(), targetUri);
        try {
            ReplayHttpClient.ReplayResult result = httpClient.send(captured, targetUri, request.includeOriginalHeaders());
            replay.setRequestHeadersJson(result.requestHeaders());
            replay.setResponseStatus(result.responseStatus());
            replay.setResponseHeadersJson(result.responseHeaders());
            replay.setResponseBodyText(result.responseBodyText());
            replay.setResponseBodyTruncated(result.responseBodyTruncated());
            replay.setDurationMs(result.durationMs());
            replay.setSuccess(true);
            log.info("replay succeeded requestUid={} status={} durationMs={}", captured.getRequestUid(), result.responseStatus(), result.durationMs());
        } catch (Exception ex) {
            replay.setRequestHeadersJson(objectMapper.createObjectNode());
            replay.setSuccess(false);
            replay.setErrorMessage(ex.getMessage());
            log.warn("replay failed requestUid={} error={}", captured.getRequestUid(), ex.getMessage());
        }
        return mapper.toResponse(repository.save(replay));
    }

    @Transactional(readOnly = true)
    public ReplayResponse get(String replayId) {
        return repository.findById(replayId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Replay not found"));
    }

    private ReplayEntity baseReplay(CapturedRequestEntity captured, URI targetUri, boolean includeOriginalHeaders) {
        ReplayEntity replay = new ReplayEntity();
        replay.setId(ids.ulid());
        replay.setCapturedRequest(captured);
        replay.setReplayedAt(Instant.now(clock));
        replay.setTargetUrl(targetUri.toString());
        replay.setIncludedOriginalHeaders(includeOriginalHeaders);
        replay.setRequestHeadersJson(objectMapper.createObjectNode());
        replay.setResponseBodyTruncated(false);
        replay.setSuccess(false);
        return replay;
    }
}
