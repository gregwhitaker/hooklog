package com.hooklog.api.replay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hooklog.api.capture.CapturedRequestEntity;
import com.hooklog.api.config.HooklogProperties;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ReplayHttpClient {
    private static final int RESPONSE_BODY_LIMIT = 64 * 1024;
    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "host", "content-length", "connection", "transfer-encoding", "keep-alive",
            "proxy-authenticate", "proxy-authorization", "te", "trailer", "upgrade"
    );
    private final HttpClient client;
    private final HooklogProperties properties;
    private final ObjectMapper objectMapper;

    public ReplayHttpClient(HooklogProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.replayTimeoutMs()))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public ReplayResult send(CapturedRequestEntity captured, URI targetUri, boolean includeOriginalHeaders) throws Exception {
        Map<String, java.util.List<String>> headers = outboundHeaders(captured, includeOriginalHeaders);
        HttpRequest.Builder builder = HttpRequest.newBuilder(targetUri)
                .timeout(Duration.ofMillis(properties.replayTimeoutMs()))
                .method(captured.getMethod(), HttpRequest.BodyPublishers.ofByteArray(captured.getBodyBytes() == null ? new byte[0] : captured.getBodyBytes()));
        headers.forEach((name, values) -> values.forEach(value -> builder.header(name, value)));
        builder.header("x-hooklog-replayed", "true");
        builder.header("x-hooklog-original-request-id", captured.getRequestUid());

        long started = System.nanoTime();
        HttpResponse<byte[]> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
        int durationMs = (int) Duration.ofNanos(System.nanoTime() - started).toMillis();
        byte[] responseBody = response.body() == null ? new byte[0] : response.body();
        boolean truncated = responseBody.length > RESPONSE_BODY_LIMIT;
        String responseText = new String(responseBody, 0, Math.min(responseBody.length, RESPONSE_BODY_LIMIT), StandardCharsets.UTF_8);
        return new ReplayResult(
                objectMapper.valueToTree(headers),
                response.statusCode(),
                objectMapper.valueToTree(response.headers().map()),
                responseText,
                truncated,
                durationMs
        );
    }

    public Map<String, java.util.List<String>> outboundHeaders(CapturedRequestEntity captured, boolean includeOriginalHeaders) {
        Map<String, java.util.List<String>> headers = new LinkedHashMap<>();
        if (!includeOriginalHeaders || captured.getHeadersJson() == null || !captured.getHeadersJson().isObject()) {
            return headers;
        }
        captured.getHeadersJson().fields().forEachRemaining(field -> {
            String name = field.getKey().toLowerCase(Locale.ROOT);
            if (HOP_BY_HOP_HEADERS.contains(name)) {
                return;
            }
            java.util.List<String> values = new java.util.ArrayList<>();
            JsonNode node = field.getValue();
            if (node.isArray()) {
                node.forEach(value -> values.add(value.asText()));
            } else if (node.isTextual()) {
                values.add(node.asText());
            }
            if (!values.isEmpty()) {
                headers.put(name, values);
            }
        });
        return headers;
    }

    public record ReplayResult(
            JsonNode requestHeaders,
            int responseStatus,
            JsonNode responseHeaders,
            String responseBodyText,
            boolean responseBodyTruncated,
            int durationMs
    ) {
    }
}
