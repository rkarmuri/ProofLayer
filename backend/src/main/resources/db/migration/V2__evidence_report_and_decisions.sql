CREATE TABLE job_candidates (
    job_id UUID NOT NULL REFERENCES jobs (id),
    candidate_id UUID NOT NULL REFERENCES candidates (id),
    created_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (job_id, candidate_id)
);

CREATE INDEX idx_job_candidates_candidate_id ON job_candidates (candidate_id);

CREATE TABLE evidence (
    id UUID PRIMARY KEY,
    assessment_session_id UUID NOT NULL REFERENCES assessment_sessions (id),
    question_id UUID NOT NULL REFERENCES questions (id),
    answer_id UUID NOT NULL REFERENCES answers (id),
    skill_name TEXT NOT NULL,
    evidence_type TEXT NOT NULL,
    evidence_strength TEXT NOT NULL,
    evidence_text TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT evidence_type_check CHECK (evidence_type IN (
        'DIRECT_CORRECTNESS',
        'APPLIED_REASONING',
        'SCENARIO_REASONING',
        'DIAGNOSTIC_REASONING',
        'TRADEOFF_REASONING',
        'BEHAVIORAL_ACTION',
        'DOMAIN_EXPERIENCE',
        'CONSISTENCY',
        'MISCONCEPTION',
        'MISSING_EVIDENCE',
        'NO_EVIDENCE',
        'SELF_ADMITTED_GAP'
    )),
    CONSTRAINT evidence_strength_check CHECK (evidence_strength IN ('STRONG', 'MODERATE', 'WEAK', 'NONE'))
);

CREATE INDEX idx_evidence_assessment_session_id ON evidence (assessment_session_id);
CREATE INDEX idx_evidence_question_id ON evidence (question_id);
CREATE INDEX idx_evidence_answer_id ON evidence (answer_id);

CREATE TABLE skill_assessments (
    id UUID PRIMARY KEY,
    verification_request_id UUID NOT NULL REFERENCES verification_requests (id),
    skill_map_item_id UUID NOT NULL REFERENCES skill_map_items (id),
    resume_claim TEXT,
    demonstrated_level TEXT NOT NULL,
    confidence TEXT NOT NULL,
    status TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT skill_assessments_verification_skill_unique UNIQUE (verification_request_id, skill_map_item_id),
    CONSTRAINT skill_assessments_demonstrated_level_check CHECK (demonstrated_level IN (
        'DEMONSTRATED',
        'PARTIALLY_DEMONSTRATED',
        'LIMITED_EVIDENCE',
        'NOT_ASSESSED'
    )),
    CONSTRAINT skill_assessments_confidence_check CHECK (confidence IN ('HIGH', 'MEDIUM', 'LOW', 'NONE')),
    CONSTRAINT skill_assessments_status_check CHECK (status IN (
        'UNVERIFIED',
        'PARTIALLY_VERIFIED',
        'VERIFIED',
        'INSUFFICIENT_EVIDENCE',
        'NOT_ASSESSED'
    ))
);

CREATE INDEX idx_skill_assessments_verification_request_id ON skill_assessments (verification_request_id);

CREATE TABLE skill_assessment_evidence (
    skill_assessment_id UUID NOT NULL REFERENCES skill_assessments (id),
    evidence_id UUID NOT NULL REFERENCES evidence (id),
    PRIMARY KEY (skill_assessment_id, evidence_id)
);

CREATE TABLE candidate_feedback (
    id UUID PRIMARY KEY,
    assessment_session_id UUID NOT NULL UNIQUE REFERENCES assessment_sessions (id),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE candidate_feedback_items (
    id UUID PRIMARY KEY,
    candidate_feedback_id UUID NOT NULL REFERENCES candidate_feedback (id),
    kind TEXT NOT NULL,
    sequence INTEGER NOT NULL,
    text TEXT NOT NULL,
    CONSTRAINT candidate_feedback_items_kind_check CHECK (kind IN ('GLOW', 'GROW')),
    CONSTRAINT candidate_feedback_items_sequence_positive CHECK (sequence >= 1)
);

CREATE INDEX idx_candidate_feedback_items_feedback_id ON candidate_feedback_items (candidate_feedback_id);

CREATE TABLE verification_report_summaries (
    verification_request_id UUID PRIMARY KEY REFERENCES verification_requests (id),
    overall_evidence TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT verification_report_summaries_overall_evidence_check CHECK (overall_evidence IN (
        'STRONG',
        'MODERATE',
        'LIMITED',
        'INSUFFICIENT'
    ))
);

CREATE TABLE report_highlights (
    id UUID PRIMARY KEY,
    verification_request_id UUID NOT NULL REFERENCES verification_requests (id),
    kind TEXT NOT NULL,
    sequence INTEGER NOT NULL,
    text TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT report_highlights_kind_check CHECK (kind IN ('STRENGTH', 'GAP')),
    CONSTRAINT report_highlights_sequence_positive CHECK (sequence >= 1)
);

CREATE INDEX idx_report_highlights_verification_request_id ON report_highlights (verification_request_id);

CREATE TABLE interview_focus_items (
    id UUID PRIMARY KEY,
    verification_request_id UUID NOT NULL REFERENCES verification_requests (id),
    sequence INTEGER NOT NULL,
    text TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT interview_focus_items_sequence_positive CHECK (sequence >= 1),
    CONSTRAINT interview_focus_items_verification_sequence_unique UNIQUE (verification_request_id, sequence)
);

CREATE INDEX idx_interview_focus_items_verification_request_id ON interview_focus_items (verification_request_id);

CREATE TABLE recruiter_decisions (
    id UUID PRIMARY KEY,
    verification_request_id UUID NOT NULL UNIQUE REFERENCES verification_requests (id),
    decision TEXT NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT recruiter_decisions_decision_check CHECK (decision IN (
        'INTERVIEW',
        'REVIEW',
        'DO_NOT_ADVANCE'
    ))
);
