package com.hooklog.api.endpoint;

import com.hooklog.api.common.error.NotFoundException;
import com.hooklog.api.common.ids.IdGenerator;
import com.hooklog.api.endpoint.EndpointDtos.CreateEndpointRequest;
import com.hooklog.api.endpoint.EndpointDtos.EndpointResponse;
import com.hooklog.api.endpoint.EndpointDtos.UpdateEndpointRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EndpointService {
    private static final Logger log = LoggerFactory.getLogger(EndpointService.class);
    private final EndpointRepository repository;
    private final EndpointMapper mapper;
    private final IdGenerator ids;
    private final Clock clock;

    public EndpointService(EndpointRepository repository, EndpointMapper mapper, IdGenerator ids, Clock clock) {
        this.repository = repository;
        this.mapper = mapper;
        this.ids = ids;
        this.clock = clock;
    }

    @Transactional
    public EndpointResponse create(CreateEndpointRequest request) {
        EndpointEntity endpoint = new EndpointEntity();
        endpoint.setId(ids.ulid());
        endpoint.setPublicId(uniquePublicId());
        endpoint.setName(blankToNull(request.name()));
        endpoint.setCreatedAt(Instant.now(clock));
        endpoint.setRequestCount(0);
        EndpointEntity saved = repository.save(endpoint);
        log.info("endpoint created publicId={}", saved.getPublicId());
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EndpointResponse> list() {
        return repository.findTop50ByDeletedAtIsNullOrderByCreatedAtDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EndpointEntity activeEntity(String publicId) {
        return repository.findByPublicIdAndDeletedAtIsNull(publicId)
                .orElseThrow(() -> new NotFoundException("Endpoint not found"));
    }

    @Transactional(readOnly = true)
    public EndpointResponse get(String publicId) {
        return mapper.toResponse(activeEntity(publicId));
    }

    @Transactional
    public EndpointResponse update(String publicId, UpdateEndpointRequest request) {
        EndpointEntity endpoint = activeEntity(publicId);
        endpoint.setName(blankToNull(request.name()));
        return mapper.toResponse(endpoint);
    }

    @Transactional
    public void delete(String publicId) {
        EndpointEntity endpoint = repository.findByPublicId(publicId)
                .orElse(null);
        if (endpoint == null || endpoint.getDeletedAt() != null) {
            return;
        }
        endpoint.setDeletedAt(Instant.now(clock));
    }

    private String uniquePublicId() {
        String publicId;
        do {
            publicId = ids.endpointPublicId();
        } while (repository.existsByPublicId(publicId));
        return publicId;
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
