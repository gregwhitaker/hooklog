package com.hooklog.api.capture;

import com.fasterxml.jackson.databind.JsonNode;
import com.hooklog.api.endpoint.EndpointEntity;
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
@Table(name = "captured_request")
public class CapturedRequestEntity {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "endpoint_id", nullable = false)
    private EndpointEntity endpoint;

    @Column(name = "request_uid", nullable = false, unique = true)
    private String requestUid;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(nullable = false)
    private String method;

    private String scheme;
    private String host;

    @Column(nullable = false, columnDefinition = "text")
    private String path;

    @Column(name = "query_string", columnDefinition = "text")
    private String queryString;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "headers_json", nullable = false, columnDefinition = "jsonb")
    private JsonNode headersJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "query_params_json", nullable = false, columnDefinition = "jsonb")
    private JsonNode queryParamsJson;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "body_text", columnDefinition = "text")
    private String bodyText;

    @Column(name = "body_bytes", columnDefinition = "bytea")
    private byte[] bodyBytes;

    @Column(name = "body_size_bytes", nullable = false)
    private int bodySizeBytes;

    @Column(name = "remote_ip")
    private String remoteIp;

    @Column(name = "user_agent", columnDefinition = "text")
    private String userAgent;

    @Column(name = "capture_error", columnDefinition = "text")
    private String captureError;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public EndpointEntity getEndpoint() { return endpoint; }
    public void setEndpoint(EndpointEntity endpoint) { this.endpoint = endpoint; }
    public String getRequestUid() { return requestUid; }
    public void setRequestUid(String requestUid) { this.requestUid = requestUid; }
    public Instant getReceivedAt() { return receivedAt; }
    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getScheme() { return scheme; }
    public void setScheme(String scheme) { this.scheme = scheme; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getQueryString() { return queryString; }
    public void setQueryString(String queryString) { this.queryString = queryString; }
    public JsonNode getHeadersJson() { return headersJson; }
    public void setHeadersJson(JsonNode headersJson) { this.headersJson = headersJson; }
    public JsonNode getQueryParamsJson() { return queryParamsJson; }
    public void setQueryParamsJson(JsonNode queryParamsJson) { this.queryParamsJson = queryParamsJson; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public String getBodyText() { return bodyText; }
    public void setBodyText(String bodyText) { this.bodyText = bodyText; }
    public byte[] getBodyBytes() { return bodyBytes; }
    public void setBodyBytes(byte[] bodyBytes) { this.bodyBytes = bodyBytes; }
    public int getBodySizeBytes() { return bodySizeBytes; }
    public void setBodySizeBytes(int bodySizeBytes) { this.bodySizeBytes = bodySizeBytes; }
    public String getRemoteIp() { return remoteIp; }
    public void setRemoteIp(String remoteIp) { this.remoteIp = remoteIp; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public String getCaptureError() { return captureError; }
    public void setCaptureError(String captureError) { this.captureError = captureError; }
}
