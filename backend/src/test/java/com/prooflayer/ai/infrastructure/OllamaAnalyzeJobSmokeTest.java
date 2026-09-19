package com.prooflayer.ai.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.JobAnalysisParser;
import com.prooflayer.ai.JobAnalysisPromptFactory;
import com.prooflayer.ai.JobAnalysisRequest;
import com.prooflayer.ai.fixtures.SkillMapFixture;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("ollama")
@EnabledIfEnvironmentVariable(named = "RUN_OLLAMA_SMOKE", matches = "true")
class OllamaAnalyzeJobSmokeTest {

    @Test
    void analyzeJobAgainstLocalOllama() {
        String baseUrl = System.getenv().getOrDefault("OLLAMA_BASE_URL", "http://localhost:11434");
        String model = System.getenv().getOrDefault("AI_MODEL", "llama3.2");
        OllamaAiProvider provider = new OllamaAiProvider(
                new HttpOllamaClient(baseUrl, 60_000),
                new JobAnalysisParser(new ObjectMapper()),
                new JobAnalysisPromptFactory(),
                model
        );
        SkillMapFixture fixture = provider.generateStructured(
                AiOperation.ANALYZE_JOB,
                new JobAnalysisRequest(
                        "Java Backend Engineer",
                        "MID_LEVEL",
                        "Strong Java experience building backend services. Spring Boot REST APIs and PostgreSQL required."
                ),
                SkillMapFixture.class
        );
        assertThat(fixture.items()).isNotEmpty();
        assertThat(fixture.items().getFirst().skillName()).isNotBlank();
    }
}
