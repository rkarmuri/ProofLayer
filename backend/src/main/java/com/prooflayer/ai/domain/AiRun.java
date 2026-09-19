package com.prooflayer.ai.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "ai_runs")
public class AiRun extends IdentifiedEntity {

    @Column(name = "operation_type", nullable = false)
    private String operationType;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String model;

    @Column(name = "prompt_version", nullable = false)
    private String promptVersion;

    @Column(name = "input_schema_version", nullable = false)
    private String inputSchemaVersion;

    @Column(name = "output_schema_version", nullable = false)
    private String outputSchemaVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AiRunStatus status;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "latency_ms")
    private Integer latencyMs;

    protected AiRun() {
    }

    public AiRun(
            String operationType,
            String provider,
            String model,
            String promptVersion,
            String inputSchemaVersion,
            String outputSchemaVersion,
            AiRunStatus status,
            String errorCode,
            Integer latencyMs
    ) {
        this.operationType = operationType;
        this.provider = provider;
        this.model = model;
        this.promptVersion = promptVersion;
        this.inputSchemaVersion = inputSchemaVersion;
        this.outputSchemaVersion = outputSchemaVersion;
        this.status = status;
        this.errorCode = errorCode;
        this.latencyMs = latencyMs;
    }

    public String getOperationType() {
        return operationType;
    }

    public String getProvider() {
        return provider;
    }

    public String getModel() {
        return model;
    }

    public AiRunStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Integer getLatencyMs() {
        return latencyMs;
    }
}
