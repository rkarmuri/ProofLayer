package com.prooflayer.verification.infrastructure;

import com.prooflayer.verification.domain.AssessmentSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AssessmentSessionRepository extends JpaRepository<AssessmentSession, UUID> {

    Optional<AssessmentSession> findByVerificationRequestId(UUID verificationRequestId);
}
