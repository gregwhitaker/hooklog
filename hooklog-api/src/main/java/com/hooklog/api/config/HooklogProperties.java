package com.hooklog.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hooklog")
public record HooklogProperties(
        String baseUrl,
        int retentionDays,
        int maxBodyBytes,
        int replayTimeoutMs,
        boolean allowPrivateReplayTargets
) {
}
