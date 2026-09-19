CREATE TABLE ai_runs (
    id UUID PRIMARY KEY,
    operation_type TEXT NOT NULL,
    provider TEXT NOT NULL,
    model TEXT NOT NULL,
    prompt_version TEXT NOT NULL,
    input_schema_version TEXT NOT NULL,
    output_schema_version TEXT NOT NULL,
    status TEXT NOT NULL,
    error_code TEXT,
    latency_ms INTEGER,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT ai_runs_status_check CHECK (status IN ('SUCCESS', 'FAILED')),
    CONSTRAINT ai_runs_provider_check CHECK (provider IN ('mock', 'ollama'))
);

CREATE INDEX idx_ai_runs_created_at ON ai_runs (created_at);
CREATE INDEX idx_ai_runs_operation_type ON ai_runs (operation_type);
