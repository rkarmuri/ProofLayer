package com.prooflayer.evaluation.domain;

import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.shared.domain.AuditedEntity;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.verification.domain.VerificationRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "skill_assessments")
public class SkillAssessment extends AuditedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_request_id", nullable = false)
    private VerificationRequest verificationRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_map_item_id", nullable = false)
    private SkillMapItem skillMapItem;

    @Column(name = "resume_claim")
    private String resumeClaim;

    @Enumerated(EnumType.STRING)
    @Column(name = "demonstrated_level", nullable = false)
    private DemonstratedLevel demonstratedLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvidenceConfidence confidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillAssessmentStatus status;

    @ManyToMany
    @JoinTable(
            name = "skill_assessment_evidence",
            joinColumns = @JoinColumn(name = "skill_assessment_id"),
            inverseJoinColumns = @JoinColumn(name = "evidence_id")
    )
    private Set<Evidence> supportingEvidence = new HashSet<>();

    protected SkillAssessment() {
    }

    public SkillAssessment(
            VerificationRequest verificationRequest,
            SkillMapItem skillMapItem,
            String resumeClaim,
            DemonstratedLevel demonstratedLevel,
            EvidenceConfidence confidence,
            SkillAssessmentStatus status
    ) {
        this.verificationRequest = verificationRequest;
        this.skillMapItem = skillMapItem;
        this.resumeClaim = resumeClaim;
        this.demonstratedLevel = demonstratedLevel;
        this.confidence = confidence;
        this.status = status;
    }

    public VerificationRequest getVerificationRequest() {
        return verificationRequest;
    }

    public SkillMapItem getSkillMapItem() {
        return skillMapItem;
    }

    public String getResumeClaim() {
        return resumeClaim;
    }

    public DemonstratedLevel getDemonstratedLevel() {
        return demonstratedLevel;
    }

    public EvidenceConfidence getConfidence() {
        return confidence;
    }

    public SkillAssessmentStatus getStatus() {
        return status;
    }

    public Set<Evidence> getSupportingEvidence() {
        return supportingEvidence;
    }

    public void replaceSupportingEvidence(Set<Evidence> evidence) {
        this.supportingEvidence.clear();
        this.supportingEvidence.addAll(evidence);
    }
}
