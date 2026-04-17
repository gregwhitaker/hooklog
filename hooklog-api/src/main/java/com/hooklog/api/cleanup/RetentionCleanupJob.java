package com.hooklog.api.cleanup;

import com.hooklog.api.capture.CapturedRequestRepository;
import com.hooklog.api.config.HooklogProperties;
import com.hooklog.api.endpoint.EndpointRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RetentionCleanupJob {
    private static final Logger log = LoggerFactory.getLogger(RetentionCleanupJob.class);
    private final EndpointRepository endpointRepository;
    private final CapturedRequestRepository requestRepository;
    private final HooklogProperties properties;
    private final Clock clock;

    public RetentionCleanupJob(EndpointRepository endpointRepository, CapturedRequestRepository requestRepository, HooklogProperties properties, Clock clock) {
        this.endpointRepository = endpointRepository;
        this.requestRepository = requestRepository;
        this.properties = properties;
        this.clock = clock;
    }

    @Scheduled(cron = "0 15 3 * * *")
    @Transactional
    public void cleanup() {
        Instant cutoff = Instant.now(clock).minus(properties.retentionDays(), ChronoUnit.DAYS);
        endpointRepository.findAll().forEach(endpoint ->
                requestRepository.findByEndpointIdAndReceivedAtBefore(endpoint.getId(), cutoff).forEach(requestRepository::delete)
        );
        endpointRepository.findByDeletedAtIsNotNullAndDeletedAtBefore(cutoff).forEach(endpointRepository::delete);
        log.info("retention cleanup completed cutoff={}", cutoff);
    }
}
