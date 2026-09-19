CREATE TABLE triage_assessments (
    id UUID PRIMARY KEY,
    verification_request_id UUID NOT NULL UNIQUE REFERENCES verification_requests (id),
    state TEXT NOT NULL,
    attention_summary TEXT NOT NULL,
    confidence TEXT NOT NULL,
    triage_version TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT triage_assessments_state_check CHECK (state IN (
        'NEEDS_REVIEW',
        'READY_FOR_INTERVIEW_REVIEW',
        'INSUFFICIENT_EVIDENCE',
        'INCOMPLETE',
        'NOT_YET_ASSESSED'
    )),
    CONSTRAINT triage_assessments_confidence_check CHECK (confidence IN ('HIGH', 'MEDIUM', 'LOW', 'NONE'))
);

CREATE INDEX idx_triage_assessments_state ON triage_assessments (state);

CREATE TABLE triage_reasons (
    id UUID PRIMARY KEY,
    triage_assessment_id UUID NOT NULL REFERENCES triage_assessments (id) ON DELETE CASCADE,
    skill_map_item_id UUID REFERENCES skill_map_items (id),
    skill_name TEXT,
    reason_code TEXT NOT NULL,
    reason_text TEXT NOT NULL,
    severity TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT triage_reasons_code_check CHECK (reason_code IN (
        'CRITICAL_SKILL_UNRESOLVED',
        'CLAIM_EVIDENCE_MISMATCH',
        'LOW_EVIDENCE_COVERAGE',
        'INSUFFICIENT_CONFIDENCE',
        'INCOMPLETE_ASSESSMENT',
        'ORIGINALITY_SIGNAL',
        'SESSION_INTEGRITY_SIGNAL',
        'CONFLICTING_EVIDENCE'
    )),
    CONSTRAINT triage_reasons_severity_check CHECK (severity IN ('HIGH', 'MEDIUM', 'LOW'))
);

CREATE INDEX idx_triage_reasons_assessment_id ON triage_reasons (triage_assessment_id);

CREATE TABLE triage_reason_evidence (
    triage_reason_id UUID NOT NULL REFERENCES triage_reasons (id) ON DELETE CASCADE,
    evidence_id UUID NOT NULL REFERENCES evidence (id),
    PRIMARY KEY (triage_reason_id, evidence_id)
);

CREATE TABLE triage_reason_answers (
    triage_reason_id UUID NOT NULL REFERENCES triage_reasons (id) ON DELETE CASCADE,
    answer_id UUID NOT NULL REFERENCES answers (id),
    PRIMARY KEY (triage_reason_id, answer_id)
);
