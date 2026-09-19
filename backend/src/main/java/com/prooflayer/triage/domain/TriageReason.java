package com.prooflayer.triage.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "triage_reasons")
public class TriageReason extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "triage_assessment_id", nullable = false)
    private TriageAssessment triageAssessment;

    @Column(name = "skill_map_item_id")
    private UUID skillMapItemId;

    @Column(name = "skill_name")
    private String skillName;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason_code", nullable = false)
    private TriageReasonCode reasonCode;

    @Column(name = "reason_text", nullable = false)
    private String reasonText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TriageSeverity severity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "triage_reason_evidence", joinColumns = @JoinColumn(name = "triage_reason_id"))
    @Column(name = "evidence_id")
    private List<UUID> supportingEvidenceIds = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "triage_reason_answers", joinColumns = @JoinColumn(name = "triage_reason_id"))
    @Column(name = "answer_id")
    private List<UUID> supportingAnswerIds = new ArrayList<>();

    protected TriageReason() {
    }

    public TriageReason(
            TriageAssessment triageAssessment,
            UUID skillMapItemId,
            String skillName,
            TriageReasonCode reasonCode,
            String reasonText,
            TriageSeverity severity,
            List<UUID> supportingEvidenceIds,
            List<UUID> supportingAnswerIds
    ) {
        this.triageAssessment = triageAssessment;
        this.skillMapItemId = skillMapItemId;
        this.skillName = skillName;
        this.reasonCode = reasonCode;
        this.reasonText = reasonText;
        this.severity = severity;
        this.supportingEvidenceIds = supportingEvidenceIds == null ? new ArrayList<>() : new ArrayList<>(supportingEvidenceIds);
        this.supportingAnswerIds = supportingAnswerIds == null ? new ArrayList<>() : new ArrayList<>(supportingAnswerIds);
    }

    public UUID getSkillMapItemId() {
        return skillMapItemId;
    }

    public String getSkillName() {
        return skillName;
    }

    public TriageReasonCode getReasonCode() {
        return reasonCode;
    }

    public String getReasonText() {
        return reasonText;
    }

    public TriageSeverity getSeverity() {
        return severity;
    }

    public List<UUID> getSupportingEvidenceIds() {
        return supportingEvidenceIds;
    }

    public List<UUID> getSupportingAnswerIds() {
        return supportingAnswerIds;
    }
}
