package com.prooflayer.ai.fixtures;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.prooflayer.reporting.domain.OverallEvidence;

import java.util.List;

public record RecruiterReportFixture(
        OverallEvidence overallEvidence,
        List<String> strengths,
        List<String> gaps,
        @JsonProperty("interviewFocus") List<String> interviewFocus
) {
}
