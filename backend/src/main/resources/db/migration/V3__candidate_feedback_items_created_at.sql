ALTER TABLE candidate_feedback_items
    ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now();
