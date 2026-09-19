package com.prooflayer.reporting.domain;

import com.prooflayer.verification.domain.VerificationRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verification_report_summaries")
public class VerificationReportSummary {

    @Id
    @Column(name = "verification_request_id")
    private UUID verificationRequestId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "verification_request_id")
    private VerificationRequest verificationRequest;

    @Enumerated(EnumType.STRING)
    @Column(name = "overall_evidence", nullable = false)
    private OverallEvidence overallEvidence;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected VerificationReportSummary() {
    }

    public VerificationReportSummary(VerificationRequest verificationRequest, OverallEvidence overallEvidence) {
        this.verificationRequest = verificationRequest;
        this.overallEvidence = overallEvidence;
    }

    @PrePersist
    void assignCreatedAt() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public OverallEvidence getOverallEvidence() {
        return overallEvidence;
    }
}
