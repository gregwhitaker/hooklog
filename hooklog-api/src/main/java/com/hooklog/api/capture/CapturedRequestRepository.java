package com.hooklog.api.capture;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CapturedRequestRepository extends JpaRepository<CapturedRequestEntity, String> {
    @Query(value = """
            select r.* from captured_request r
            join endpoint e on e.id = r.endpoint_id
            where e.public_id = :publicId
              and (:method is null or r.method = :method)
              and (:q is null
                   or lower(r.path) like lower(concat('%', :q, '%'))
                   or lower(cast(r.headers_json as text)) like lower(concat('%', :q, '%'))
                   or lower(coalesce(r.body_text, '')) like lower(concat('%', :q, '%')))
            order by r.received_at desc
            limit :limit
            """, nativeQuery = true)
    List<CapturedRequestEntity> search(@Param("publicId") String publicId, @Param("method") String method, @Param("q") String q, @Param("limit") int limit);

    List<CapturedRequestEntity> findByEndpointIdAndReceivedAtBefore(String endpointId, Instant before);
}
