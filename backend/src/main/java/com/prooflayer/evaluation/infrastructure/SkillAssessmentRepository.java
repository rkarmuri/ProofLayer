package com.prooflayer.evaluation.infrastructure;

import com.prooflayer.evaluation.domain.SkillAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SkillAssessmentRepository extends JpaRepository<SkillAssessment, UUID> {

    List<SkillAssessment> findByVerificationRequestId(UUID verificationRequestId);
}
