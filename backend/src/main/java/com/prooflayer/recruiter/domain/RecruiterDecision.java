package com.prooflayer.recruiter.domain;

import com.prooflayer.shared.domain.AuditedEntity;
import com.prooflayer.verification.domain.VerificationRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "recruiter_decisions")
public class RecruiterDecision extends AuditedEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_request_id", nullable = false, unique = true)
    private VerificationRequest verificationRequest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecruiterDecisionType decision;

    @Column
    private String notes;

    protected RecruiterDecision() {
    }

    public RecruiterDecision(VerificationRequest verificationRequest, RecruiterDecisionType decision, String notes) {
        this.verificationRequest = verificationRequest;
        this.decision = decision;
        this.notes = notes;
    }

    public RecruiterDecisionType getDecision() {
        return decision;
    }

    public String getNotes() {
        return notes;
    }

    public void update(RecruiterDecisionType decision, String notes) {
        this.decision = decision;
        this.notes = notes;
    }
}
