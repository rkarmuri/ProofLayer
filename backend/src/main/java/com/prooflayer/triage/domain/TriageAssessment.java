package com.prooflayer.triage.domain;

import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.shared.domain.AuditedEntity;
import com.prooflayer.verification.domain.VerificationRequest;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "triage_assessments")
public class TriageAssessment extends AuditedEntity {

    public static final String VERSION = "v0.3-deterministic";

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_request_id", nullable = false, unique = true)
    private VerificationRequest verificationRequest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TriageState state;

    @Column(name = "attention_summary", nullable = false)
    private String attentionSummary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvidenceConfidence confidence;

    @Column(name = "triage_version", nullable = false)
    private String triageVersion = VERSION;

    @OneToMany(mappedBy = "triageAssessment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("createdAt ASC")
    private List<TriageReason> reasons = new ArrayList<>();

    protected TriageAssessment() {
    }

    public TriageAssessment(
            VerificationRequest verificationRequest,
            TriageState state,
            String attentionSummary,
            EvidenceConfidence confidence
    ) {
        this.verificationRequest = verificationRequest;
        this.state = state;
        this.attentionSummary = attentionSummary;
        this.confidence = confidence;
        this.triageVersion = VERSION;
    }

    public VerificationRequest getVerificationRequest() {
        return verificationRequest;
    }

    public TriageState getState() {
        return state;
    }

    public String getAttentionSummary() {
        return attentionSummary;
    }

    public EvidenceConfidence getConfidence() {
        return confidence;
    }

    public String getTriageVersion() {
        return triageVersion;
    }

    public List<TriageReason> getReasons() {
        return reasons;
    }

    public void replace(
            TriageState state,
            String attentionSummary,
            EvidenceConfidence confidence,
            List<TriageReason> nextReasons
    ) {
        this.state = state;
        this.attentionSummary = attentionSummary;
        this.confidence = confidence;
        this.triageVersion = VERSION;
        this.reasons.clear();
        this.reasons.addAll(nextReasons);
    }
}
