package com.hooklog.api.endpoint;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EndpointRepository extends JpaRepository<EndpointEntity, String> {
    Optional<EndpointEntity> findByPublicIdAndDeletedAtIsNull(String publicId);

    Optional<EndpointEntity> findByPublicId(String publicId);

    boolean existsByPublicId(String publicId);

    List<EndpointEntity> findTop50ByDeletedAtIsNullOrderByCreatedAtDesc();

    List<EndpointEntity> findByDeletedAtIsNotNullAndDeletedAtBefore(Instant before);
}
