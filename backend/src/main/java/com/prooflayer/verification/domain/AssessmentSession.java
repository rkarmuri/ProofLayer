package com.prooflayer.verification.domain;

import com.prooflayer.shared.domain.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "assessment_sessions")
public class AssessmentSession extends AuditedEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_request_id", nullable = false, unique = true)
    private VerificationRequest verificationRequest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssessmentSessionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_mode")
    private SessionMode sessionMode;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected AssessmentSession() {
    }

    public AssessmentSession(
            VerificationRequest verificationRequest,
            AssessmentSessionStatus status,
            SessionMode sessionMode
    ) {
        this.verificationRequest = verificationRequest;
        this.status = status;
        this.sessionMode = sessionMode;
    }

    public VerificationRequest getVerificationRequest() {
        return verificationRequest;
    }

    public AssessmentSessionStatus getStatus() {
        return status;
    }

    public SessionMode getSessionMode() {
        return sessionMode;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void updateStatus(AssessmentSessionStatus status) {
        this.status = status;
    }

    public void markStarted(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public void markCompleted(Instant completedAt) {
        this.completedAt = completedAt;
        this.status = AssessmentSessionStatus.COMPLETED;
    }
}
