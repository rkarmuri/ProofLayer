package com.prooflayer.ai.fixtures;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;

import java.util.List;

public record SkillAssessmentsFixture(List<SkillAssessmentFixture> assessments) {

    public record SkillAssessmentFixture(
            String skillName,
            @JsonProperty("resumeClaim") String resumeClaim,
            DemonstratedLevel demonstratedLevel,
            EvidenceConfidence confidence,
            SkillAssessmentStatus status
    ) {
    }
}
