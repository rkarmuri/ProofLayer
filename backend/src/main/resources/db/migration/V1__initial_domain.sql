CREATE TABLE jobs (
    id UUID PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    role_level TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT jobs_role_level_check CHECK (role_level IN ('JUNIOR', 'MID_LEVEL', 'SENIOR'))
);

CREATE TABLE candidates (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT candidates_email_unique UNIQUE (email)
);

CREATE TABLE resumes (
    id UUID PRIMARY KEY,
    candidate_id UUID NOT NULL REFERENCES candidates (id),
    original_filename TEXT NOT NULL,
    content_type TEXT NOT NULL,
    storage_reference TEXT NOT NULL,
    extracted_text TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_resumes_candidate_id ON resumes (candidate_id);

CREATE TABLE skill_map_items (
    id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES jobs (id),
    skill_name TEXT NOT NULL,
    required_or_preferred TEXT NOT NULL,
    importance TEXT NOT NULL,
    expected_role_level TEXT NOT NULL,
    competency_areas TEXT,
    verification_priority TEXT NOT NULL,
    source_excerpt TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT skill_map_items_required_or_preferred_check
        CHECK (required_or_preferred IN ('REQUIRED', 'PREFERRED')),
    CONSTRAINT skill_map_items_importance_check
        CHECK (importance IN ('HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT skill_map_items_expected_role_level_check
        CHECK (expected_role_level IN ('JUNIOR', 'MID_LEVEL', 'SENIOR')),
    CONSTRAINT skill_map_items_verification_priority_check
        CHECK (verification_priority IN ('HIGH', 'MEDIUM', 'LOW'))
);

CREATE INDEX idx_skill_map_items_job_id ON skill_map_items (job_id);

CREATE TABLE verification_requests (
    id UUID PRIMARY KEY,
    job_id UUID NOT NULL REFERENCES jobs (id),
    candidate_id UUID NOT NULL REFERENCES candidates (id),
    resume_id UUID NOT NULL REFERENCES resumes (id),
    status TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT verification_requests_status_check
        CHECK (status IN ('CREATED', 'INVITED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_verification_requests_job_id ON verification_requests (job_id);
CREATE INDEX idx_verification_requests_candidate_id ON verification_requests (candidate_id);
CREATE INDEX idx_verification_requests_resume_id ON verification_requests (resume_id);

CREATE TABLE assessment_sessions (
    id UUID PRIMARY KEY,
    verification_request_id UUID NOT NULL REFERENCES verification_requests (id),
    status TEXT NOT NULL,
    session_mode TEXT,
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT assessment_sessions_verification_request_id_unique UNIQUE (verification_request_id),
    CONSTRAINT assessment_sessions_status_check
        CHECK (status IN (
            'CREATED',
            'CONSENTED',
            'DEVICE_READY',
            'STARTED',
            'IN_PROGRESS',
            'COMPLETED',
            'EXPIRED',
            'CANCELLED',
            'FAILED_TECHNICAL'
        )),
    CONSTRAINT assessment_sessions_session_mode_check
        CHECK (session_mode IS NULL OR session_mode IN ('VIDEO_STANDARD', 'VIDEO_EVIDENCE_LIMITED'))
);

CREATE TABLE questions (
    id UUID PRIMARY KEY,
    assessment_session_id UUID NOT NULL REFERENCES assessment_sessions (id),
    sequence INTEGER NOT NULL,
    text TEXT NOT NULL,
    question_type TEXT NOT NULL,
    verification_target_reference UUID,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT questions_session_sequence_unique UNIQUE (assessment_session_id, sequence),
    CONSTRAINT questions_sequence_positive CHECK (sequence >= 1),
    CONSTRAINT questions_question_type_check
        CHECK (question_type IN (
            'BASELINE',
            'APPLICATION',
            'RESUME_PROBE',
            'SCENARIO',
            'DIAGNOSIS',
            'TRADEOFF',
            'FOLLOW_UP',
            'CROSS_SKILL',
            'BEHAVIORAL'
        ))
);

CREATE INDEX idx_questions_assessment_session_id ON questions (assessment_session_id);

CREATE TABLE answers (
    id UUID PRIMARY KEY,
    assessment_session_id UUID NOT NULL REFERENCES assessment_sessions (id),
    question_id UUID NOT NULL REFERENCES questions (id),
    answer_text TEXT NOT NULL,
    submitted_at TIMESTAMPTZ NOT NULL,
    duration_seconds INTEGER,
    session_mode TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT answers_question_id_unique UNIQUE (question_id),
    CONSTRAINT answers_duration_seconds_non_negative CHECK (duration_seconds IS NULL OR duration_seconds >= 0),
    CONSTRAINT answers_session_mode_check
        CHECK (session_mode IN ('VIDEO_STANDARD', 'VIDEO_EVIDENCE_LIMITED'))
);

CREATE INDEX idx_answers_assessment_session_id ON answers (assessment_session_id);
