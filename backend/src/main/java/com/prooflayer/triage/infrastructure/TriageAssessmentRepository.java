package com.prooflayer.triage.infrastructure;

import com.prooflayer.triage.domain.TriageAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TriageAssessmentRepository extends JpaRepository<TriageAssessment, UUID> {

    Optional<TriageAssessment> findByVerificationRequestId(UUID verificationRequestId);

    boolean existsByVerificationRequestId(UUID verificationRequestId);
}
