package com.prooflayer.ai;

import java.util.List;

public record JobAnalysisOutput(List<Requirement> requirements) {

    public record Requirement(
            String skill,
            String importance,
            boolean required,
            String expectedLevel,
            List<String> competencyAreas,
            String sourceExcerpt
    ) {
    }
}
