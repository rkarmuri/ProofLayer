package com.prooflayer.ai.infrastructure;

import com.prooflayer.ai.AiException;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.JobAnalysisMapper;
import com.prooflayer.ai.JobAnalysisOutput;
import com.prooflayer.ai.JobAnalysisParser;
import com.prooflayer.ai.JobAnalysisPromptFactory;
import com.prooflayer.ai.JobAnalysisRequest;
import com.prooflayer.ai.OllamaClient;
import com.prooflayer.ai.fixtures.SkillMapFixture;

public class OllamaAiProvider implements AiProvider {

    private final OllamaClient ollamaClient;
    private final JobAnalysisParser parser;
    private final JobAnalysisPromptFactory prompts;
    private final String model;

    public OllamaAiProvider(
            OllamaClient ollamaClient,
            JobAnalysisParser parser,
            JobAnalysisPromptFactory prompts,
            String model
    ) {
        this.ollamaClient = ollamaClient;
        this.parser = parser;
        this.prompts = prompts;
        this.model = model;
    }

    @Override
    public <T> T generateStructured(AiOperation operation, Object input, Class<T> outputType) {
        if (operation != AiOperation.ANALYZE_JOB) {
            throw new AiException(
                    AiException.CONFIGURATION_INVALID,
                    "Ollama currently implements ANALYZE_JOB only"
            );
        }
        if (!(input instanceof JobAnalysisRequest request)) {
            throw new AiException(AiException.CONFIGURATION_INVALID, "ANALYZE_JOB requires a JobAnalysisRequest");
        }
        if (!SkillMapFixture.class.equals(outputType)) {
            throw new AiException(AiException.CONFIGURATION_INVALID, "ANALYZE_JOB maps to SkillMapFixture");
        }
        String raw = ollamaClient.chat(model, prompts.systemPrompt(), prompts.userPrompt(request));
        JobAnalysisOutput parsed = parser.parse(raw);
        SkillMapFixture mapped = JobAnalysisMapper.toSkillMapFixture(parsed, request.jobDescription());
        return outputType.cast(mapped);
    }
}
