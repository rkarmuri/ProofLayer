package com.prooflayer.ai.application;

import com.prooflayer.ai.AiException;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProperties;
import com.prooflayer.ai.JobAnalysisPromptFactory;
import com.prooflayer.ai.domain.AiRun;
import com.prooflayer.ai.domain.AiRunStatus;
import com.prooflayer.ai.infrastructure.AiRunRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiRunRecorder {

    public static final String INPUT_SCHEMA_VERSION = "v1";
    public static final String OUTPUT_SCHEMA_VERSION = "v1";

    private final AiRunRepository aiRunRepository;
    private final AiProperties properties;

    public AiRunRecorder(AiRunRepository aiRunRepository, AiProperties properties) {
        this.aiRunRepository = aiRunRepository;
        this.properties = properties;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AiOperation operation, AiRunStatus status, String errorCode, long latencyMs) {
        aiRunRepository.save(new AiRun(
                operation.name(),
                properties.provider(),
                properties.isOllama() ? properties.model() : "fixture",
                JobAnalysisPromptFactory.VERSION,
                INPUT_SCHEMA_VERSION,
                OUTPUT_SCHEMA_VERSION,
                status,
                errorCode,
                Math.toIntExact(Math.min(latencyMs, Integer.MAX_VALUE))
        ));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(AiOperation operation, AiException exception, long latencyMs) {
        record(operation, AiRunStatus.FAILED, exception.getCode(), latencyMs);
    }
}
