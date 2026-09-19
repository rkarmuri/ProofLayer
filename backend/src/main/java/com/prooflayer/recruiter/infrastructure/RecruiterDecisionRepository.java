package com.prooflayer.recruiter.infrastructure;

import com.prooflayer.recruiter.domain.RecruiterDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RecruiterDecisionRepository extends JpaRepository<RecruiterDecision, UUID> {

    Optional<RecruiterDecision> findByVerificationRequestId(UUID verificationRequestId);
}
