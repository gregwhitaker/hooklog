package com.hooklog.api.capture;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RequestNormalizationService {
    private final ObjectMapper objectMapper;

    public RequestNormalizationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JsonNode headers(HttpServletRequest request) {
        Map<String, List<String>> headers = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            List<String> values = Collections.list(request.getHeaders(name));
            headers.put(name.toLowerCase(), values);
        }
        return objectMapper.valueToTree(headers);
    }

    public JsonNode queryParams(HttpServletRequest request) {
        Map<String, List<String>> query = new LinkedHashMap<>();
        request.getParameterMap().forEach((key, values) -> query.put(key, List.of(values)));
        return objectMapper.valueToTree(query);
    }

    public String decodeBody(byte[] body, String contentType) {
        if (body.length == 0 || looksBinary(contentType)) {
            return null;
        }
        Charset charset = charsetFrom(contentType);
        return new String(body, charset);
    }

    public String bodyPreviewType(String contentType, String bodyText) {
        if (bodyText == null || bodyText.isBlank()) {
            return "empty";
        }
        String lower = contentType == null ? "" : contentType.toLowerCase();
        if (lower.contains("json") || parsesAsJson(bodyText)) {
            return "json";
        }
        if (lower.contains("application/x-www-form-urlencoded")) {
            return "form";
        }
        return "text";
    }

    public Map<String, Object> summary(CapturedRequestEntity request) {
        ObjectNode summary = objectMapper.createObjectNode();
        if ("json".equals(bodyPreviewType(request.getContentType(), request.getBodyText()))) {
            try {
                JsonNode parsed = objectMapper.readTree(request.getBodyText());
                if (parsed.isObject()) {
                    List<String> keys = new ArrayList<>();
                    parsed.fieldNames().forEachRemaining(keys::add);
                    summary.set("jsonTopLevelKeys", objectMapper.valueToTree(keys.stream().limit(8).toList()));
                }
            } catch (Exception ignored) {
                // Summary is best-effort only.
            }
        }
        return objectMapper.convertValue(summary, Map.class);
    }

    public String extractSubpath(String requestUri, String publicId, String contextPath) {
        String prefix = (contextPath == null ? "" : contextPath) + "/hook/" + publicId;
        String path = requestUri.startsWith(prefix) ? requestUri.substring(prefix.length()) : "";
        if (path.isBlank()) {
            return "/";
        }
        return URLDecoder.decode(path, StandardCharsets.UTF_8);
    }

    private boolean parsesAsJson(String bodyText) {
        try {
            objectMapper.readTree(bodyText);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean looksBinary(String contentType) {
        if (contentType == null) {
            return false;
        }
        String lower = contentType.toLowerCase();
        return lower.startsWith("image/")
                || lower.startsWith("audio/")
                || lower.startsWith("video/")
                || lower.contains("octet-stream");
    }

    private Charset charsetFrom(String contentType) {
        if (contentType == null) {
            return StandardCharsets.UTF_8;
        }
        for (String part : contentType.split(";")) {
            String trimmed = part.trim().toLowerCase();
            if (trimmed.startsWith("charset=")) {
                try {
                    return Charset.forName(trimmed.substring("charset=".length()));
                } catch (Exception ignored) {
                    return StandardCharsets.UTF_8;
                }
            }
        }
        return StandardCharsets.UTF_8;
    }
}
