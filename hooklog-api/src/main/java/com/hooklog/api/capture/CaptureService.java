package com.hooklog.api.capture;

import com.hooklog.api.capture.CaptureDtos.CaptureAck;
import com.hooklog.api.capture.CaptureDtos.RequestDetailResponse;
import com.hooklog.api.capture.CaptureDtos.RequestListResponse;
import com.hooklog.api.common.error.BadRequestException;
import com.hooklog.api.common.error.NotFoundException;
import com.hooklog.api.common.ids.IdGenerator;
import com.hooklog.api.config.HooklogProperties;
import com.hooklog.api.endpoint.EndpointEntity;
import com.hooklog.api.endpoint.EndpointService;
import com.hooklog.api.stream.SseBroker;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class CaptureService {
    private static final Logger log = LoggerFactory.getLogger(CaptureService.class);
    private final EndpointService endpointService;
    private final CapturedRequestRepository repository;
    private final CaptureMapper mapper;
    private final RequestNormalizationService normalization;
    private final IdGenerator ids;
    private final Clock clock;
    private final HooklogProperties properties;
    private final SseBroker sseBroker;

    public CaptureService(
            EndpointService endpointService,
            CapturedRequestRepository repository,
            CaptureMapper mapper,
            RequestNormalizationService normalization,
            IdGenerator ids,
            Clock clock,
            HooklogProperties properties,
            SseBroker sseBroker
    ) {
        this.endpointService = endpointService;
        this.repository = repository;
        this.mapper = mapper;
        this.normalization = normalization;
        this.ids = ids;
        this.clock = clock;
        this.properties = properties;
        this.sseBroker = sseBroker;
    }

    @Transactional
    public CaptureAck capture(String publicId, HttpServletRequest servletRequest) throws IOException {
        EndpointEntity endpoint = endpointService.activeEntity(publicId);
        byte[] body = readBody(servletRequest, properties.maxBodyBytes());
        Instant receivedAt = Instant.now(clock);

        CapturedRequestEntity captured = new CapturedRequestEntity();
        captured.setId(ids.ulid());
        captured.setEndpoint(endpoint);
        captured.setRequestUid(ids.requestUid());
        captured.setReceivedAt(receivedAt);
        captured.setMethod(servletRequest.getMethod().toUpperCase());
        captured.setScheme(servletRequest.getScheme());
        captured.setHost(servletRequest.getHeader("host"));
        captured.setPath(normalization.extractSubpath(servletRequest.getRequestURI(), publicId, servletRequest.getContextPath()));
        captured.setQueryString(servletRequest.getQueryString());
        captured.setHeadersJson(normalization.headers(servletRequest));
        captured.setQueryParamsJson(normalization.queryParams(servletRequest));
        captured.setContentType(servletRequest.getContentType());
        captured.setBodyBytes(body);
        captured.setBodySizeBytes(body.length);
        captured.setBodyText(normalization.decodeBody(body, servletRequest.getContentType()));
        captured.setRemoteIp(remoteIp(servletRequest));
        captured.setUserAgent(servletRequest.getHeader("user-agent"));

        CapturedRequestEntity saved = repository.save(captured);
        endpoint.setLastRequestAt(receivedAt);
        endpoint.setRequestCount(endpoint.getRequestCount() + 1);
        log.info("request captured publicId={} requestUid={} method={} path={}", publicId, saved.getRequestUid(), saved.getMethod(), saved.getPath());
        publishRequestCreatedAfterCommit(publicId, mapper.toSummary(saved));
        return new CaptureAck(true, saved.getRequestUid(), saved.getReceivedAt());
    }

    @Transactional(readOnly = true)
    public RequestListResponse list(String publicId, int limit, String method, String q) {
        endpointService.activeEntity(publicId);
        int boundedLimit = Math.max(1, Math.min(limit, 100));
        String normalizedMethod = method == null || method.isBlank() ? null : method.toUpperCase();
        String query = q == null || q.isBlank() ? null : q.trim();
        var items = repository.search(publicId, normalizedMethod, query, boundedLimit).stream()
                .map(mapper::toSummary)
                .toList();
        return new RequestListResponse(items, null);
    }

    @Transactional(readOnly = true)
    public RequestDetailResponse get(String requestId) {
        CapturedRequestEntity request = repository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));
        return mapper.toDetail(request);
    }

    @Transactional(readOnly = true)
    public CapturedRequestEntity entity(String requestId) {
        return repository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Request not found"));
    }

    private byte[] readBody(HttpServletRequest request, int maxBytes) throws IOException {
        ServletInputStream input = request.getInputStream();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) {
                throw new BadRequestException("Request body exceeds max size of " + maxBytes + " bytes");
            }
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    private String remoteIp(HttpServletRequest request) {
        String forwarded = request.getHeader("x-forwarded-for");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("x-real-ip");
        return realIp == null || realIp.isBlank() ? request.getRemoteAddr() : realIp;
    }

    private void publishRequestCreatedAfterCommit(String publicId, CaptureDtos.RequestSummaryResponse summary) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            sseBroker.publishRequestCreated(publicId, summary);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sseBroker.publishRequestCreated(publicId, summary);
            }
        });
    }
}
