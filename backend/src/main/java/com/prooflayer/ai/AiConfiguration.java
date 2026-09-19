package com.prooflayer.ai;

import com.prooflayer.ai.fixtures.FixtureCatalog;
import com.prooflayer.ai.infrastructure.FakeAiProvider;
import com.prooflayer.ai.infrastructure.HttpOllamaClient;
import com.prooflayer.ai.infrastructure.OllamaAiProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfiguration {

    @Bean
    JobAnalysisParser jobAnalysisParser(com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        return new JobAnalysisParser(objectMapper);
    }

    @Bean
    JobAnalysisPromptFactory jobAnalysisPromptFactory() {
        return new JobAnalysisPromptFactory();
    }

    @Bean
    public AiProvider aiProvider(
            AiProperties properties,
            FixtureCatalog fixtureCatalog,
            JobAnalysisParser parser,
            JobAnalysisPromptFactory prompts
    ) {
        if (properties.isMock()) {
            return new FakeAiProvider(fixtureCatalog);
        }
        if (properties.isOllama()) {
            if (properties.ollama().baseUrl() == null || properties.ollama().baseUrl().isBlank()) {
                throw new AiException(AiException.CONFIGURATION_INVALID, "OLLAMA_BASE_URL is required");
            }
            return new OllamaAiProvider(
                    new HttpOllamaClient(properties.ollama().baseUrl(), properties.ollama().timeoutMs()),
                    parser,
                    prompts,
                    properties.model()
            );
        }
        throw new AiException(
                AiException.CONFIGURATION_INVALID,
                "AI_PROVIDER must be mock or ollama"
        );
    }
}
