package com.prooflayer.feedback.infrastructure;

import com.prooflayer.feedback.domain.CandidateFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CandidateFeedbackRepository extends JpaRepository<CandidateFeedback, UUID> {

    Optional<CandidateFeedback> findByAssessmentSessionId(UUID assessmentSessionId);
}
