package com.hooklog.api.replay;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReplayRepository extends JpaRepository<ReplayEntity, String> {
    List<ReplayEntity> findByCapturedRequestIdOrderByReplayedAtDesc(String capturedRequestId);
}
