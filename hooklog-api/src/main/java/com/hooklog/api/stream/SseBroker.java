package com.hooklog.api.stream;

import com.hooklog.api.capture.CaptureDtos.RequestSummaryResponse;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class SseBroker {
    private static final long TIMEOUT_MS = 30 * 60 * 1000L;
    private final ConcurrentHashMap<String, Set<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String publicId) {
        SseEmitter emitter = new SseEmitter(TIMEOUT_MS);
        emitters.computeIfAbsent(publicId, ignored -> ConcurrentHashMap.newKeySet()).add(emitter);
        emitter.onCompletion(() -> remove(publicId, emitter));
        emitter.onTimeout(() -> remove(publicId, emitter));
        emitter.onError(ignored -> remove(publicId, emitter));
        try {
            emitter.send(SseEmitter.event().name("endpoint.updated").data("{\"ok\":true}"));
        } catch (IOException ignored) {
            remove(publicId, emitter);
        }
        return emitter;
    }

    public void publishRequestCreated(String publicId, RequestSummaryResponse payload) {
        Set<SseEmitter> subscribers = emitters.get(publicId);
        if (subscribers == null || subscribers.isEmpty()) {
            return;
        }
        subscribers.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().name("request.created").data(payload));
            } catch (IOException ex) {
                remove(publicId, emitter);
            }
        });
    }

    private void remove(String publicId, SseEmitter emitter) {
        Set<SseEmitter> subscribers = emitters.get(publicId);
        if (subscribers != null) {
            subscribers.remove(emitter);
        }
    }
}
