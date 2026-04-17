package com.hooklog.api.replay;

import com.fasterxml.jackson.databind.JsonNode;
import com.hooklog.api.capture.CapturedRequestEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "replay_attempt")
public class ReplayEntity {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "captured_request_id", nullable = false)
    private CapturedRequestEntity capturedRequest;

    @Column(name = "replayed_at", nullable = false)
    private Instant replayedAt;

    @Column(name = "target_url", nullable = false, columnDefinition = "text")
    private String targetUrl;

    @Column(name = "included_original_headers", nullable = false)
    private boolean includedOriginalHeaders;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "request_headers_json", nullable = false, columnDefinition = "jsonb")
    private JsonNode requestHeadersJson;

    @Column(name = "response_status")
    private Integer responseStatus;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "response_headers_json", columnDefinition = "jsonb")
    private JsonNode responseHeadersJson;

    @Column(name = "response_body_text", columnDefinition = "text")
    private String responseBodyText;

    @Column(name = "response_body_truncated", nullable = false)
    private boolean responseBodyTruncated;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(nullable = false)
    private boolean success;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public CapturedRequestEntity getCapturedRequest() { return capturedRequest; }
    public void setCapturedRequest(CapturedRequestEntity capturedRequest) { this.capturedRequest = capturedRequest; }
    public Instant getReplayedAt() { return replayedAt; }
    public void setReplayedAt(Instant replayedAt) { this.replayedAt = replayedAt; }
    public String getTargetUrl() { return targetUrl; }
    public void setTargetUrl(String targetUrl) { this.targetUrl = targetUrl; }
    public boolean isIncludedOriginalHeaders() { return includedOriginalHeaders; }
    public void setIncludedOriginalHeaders(boolean includedOriginalHeaders) { this.includedOriginalHeaders = includedOriginalHeaders; }
    public JsonNode getRequestHeadersJson() { return requestHeadersJson; }
    public void setRequestHeadersJson(JsonNode requestHeadersJson) { this.requestHeadersJson = requestHeadersJson; }
    public Integer getResponseStatus() { return responseStatus; }
    public void setResponseStatus(Integer responseStatus) { this.responseStatus = responseStatus; }
    public JsonNode getResponseHeadersJson() { return responseHeadersJson; }
    public void setResponseHeadersJson(JsonNode responseHeadersJson) { this.responseHeadersJson = responseHeadersJson; }
    public String getResponseBodyText() { return responseBodyText; }
    public void setResponseBodyText(String responseBodyText) { this.responseBodyText = responseBodyText; }
    public boolean isResponseBodyTruncated() { return responseBodyTruncated; }
    public void setResponseBodyTruncated(boolean responseBodyTruncated) { this.responseBodyTruncated = responseBodyTruncated; }
    public Integer getDurationMs() { return durationMs; }
    public void setDurationMs(Integer durationMs) { this.durationMs = durationMs; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
