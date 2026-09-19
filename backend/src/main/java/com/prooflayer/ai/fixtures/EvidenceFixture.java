package com.prooflayer.ai.fixtures;

import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evidence.domain.EvidenceStrength;
import com.prooflayer.evidence.domain.EvidenceType;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record EvidenceFixture(@JsonProperty("bySequence") Map<String, List<Item>> bySequence) {

    public record Item(
            String skillName,
            EvidenceType evidenceType,
            EvidenceStrength evidenceStrength,
            String evidenceText,
            DemonstratedLevel demonstratedLevel,
            EvidenceConfidence confidence
    ) {
    }
}
