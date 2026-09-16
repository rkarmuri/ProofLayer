package com.prooflayer.verification.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "answers")
public class Answer extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_session_id", nullable = false, updatable = false)
    private AssessmentSession assessmentSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false, unique = true, updatable = false)
    private Question question;

    @Column(name = "answer_text", nullable = false, updatable = false)
    private String answerText;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @Column(name = "duration_seconds", updatable = false)
    private Integer durationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_mode", nullable = false, updatable = false)
    private SessionMode sessionMode;

    protected Answer() {
    }

    public Answer(
            AssessmentSession assessmentSession,
            Question question,
            String answerText,
            Instant submittedAt,
            Integer durationSeconds,
            SessionMode sessionMode
    ) {
        this.assessmentSession = assessmentSession;
        this.question = question;
        this.answerText = answerText;
        this.submittedAt = submittedAt;
        this.durationSeconds = durationSeconds;
        this.sessionMode = sessionMode;
    }

    public AssessmentSession getAssessmentSession() {
        return assessmentSession;
    }

    public Question getQuestion() {
        return question;
    }

    public String getAnswerText() {
        return answerText;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public SessionMode getSessionMode() {
        return sessionMode;
    }
}
