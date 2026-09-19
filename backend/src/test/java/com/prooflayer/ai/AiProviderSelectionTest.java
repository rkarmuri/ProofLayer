package com.prooflayer.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prooflayer.ai.fixtures.FixtureCatalog;
import com.prooflayer.ai.infrastructure.FakeAiProvider;
import com.prooflayer.ai.infrastructure.OllamaAiProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiProviderSelectionTest {

    private final AiConfiguration configuration = new AiConfiguration();
    private final FixtureCatalog catalog = new FixtureCatalog(new ObjectMapper());
    private final JobAnalysisParser parser = new JobAnalysisParser(new ObjectMapper());
    private final JobAnalysisPromptFactory prompts = new JobAnalysisPromptFactory();

    @Test
    void shouldSelectFakeProviderWhenConfigured() {
        AiProvider provider = configuration.aiProvider(
                new AiProperties("mock", "llama3.2", null),
                catalog,
                parser,
                prompts
        );
        assertThat(provider).isInstanceOf(FakeAiProvider.class);
    }

    @Test
    void shouldSelectOllamaProviderWhenConfigured() {
        AiProvider provider = configuration.aiProvider(
                new AiProperties("ollama", "llama3.2", new AiProperties.Ollama("http://localhost:11434", 1_000)),
                catalog,
                parser,
                prompts
        );
        assertThat(provider).isInstanceOf(OllamaAiProvider.class);
    }

    @Test
    void rejectsUnknownProvider() {
        assertThatThrownBy(() -> configuration.aiProvider(
                new AiProperties("openai", "gpt", null),
                catalog,
                parser,
                prompts
        )).isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.CONFIGURATION_INVALID);
    }
}
