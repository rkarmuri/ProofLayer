package com.prooflayer.verification.infrastructure;

import com.prooflayer.verification.domain.VerificationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VerificationRequestRepository extends JpaRepository<VerificationRequest, UUID> {

    List<VerificationRequest> findByJobId(UUID jobId);
}
