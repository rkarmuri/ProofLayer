package com.prooflayer.ai.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prooflayer.ai.AiException;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.JobAnalysisParser;
import com.prooflayer.ai.JobAnalysisPromptFactory;
import com.prooflayer.ai.JobAnalysisRequest;
import com.prooflayer.ai.OllamaClient;
import com.prooflayer.ai.fixtures.SkillMapFixture;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OllamaAiProviderTest {

    @Test
    void analyzeJobMapsValidatedOutput() {
        OllamaClient client = (model, system, user) -> """
                {
                  "requirements": [
                    {
                      "skill": "Spring Boot",
                      "importance": "HIGH",
                      "required": true,
                      "expectedLevel": "MID_LEVEL",
                      "competencyAreas": ["services"],
                      "sourceExcerpt": "Spring Boot REST services"
                    }
                  ]
                }
                """;
        OllamaAiProvider provider = new OllamaAiProvider(
                client,
                new JobAnalysisParser(new ObjectMapper()),
                new JobAnalysisPromptFactory(),
                "llama3.2"
        );
        String jd = "Spring Boot REST services for Java teams.";
        SkillMapFixture fixture = provider.generateStructured(
                AiOperation.ANALYZE_JOB,
                new JobAnalysisRequest("Java Backend Engineer", "MID_LEVEL", jd),
                SkillMapFixture.class
        );
        assertThat(fixture.items().getFirst().skillName()).isEqualTo("Spring Boot");
        assertThat(fixture.items().getFirst().sourceExcerpt()).isEqualTo("Spring Boot REST services");
    }

    @Test
    void otherOperationsFailExplicitly() {
        OllamaAiProvider provider = new OllamaAiProvider(
                (model, system, user) -> "{}",
                new JobAnalysisParser(new ObjectMapper()),
                new JobAnalysisPromptFactory(),
                "llama3.2"
        );
        assertThatThrownBy(() -> provider.generateStructured(AiOperation.GENERATE_QUESTION, "x", Object.class))
                .isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.CONFIGURATION_INVALID);
    }
}
