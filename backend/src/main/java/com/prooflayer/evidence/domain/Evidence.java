package com.prooflayer.evidence.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import com.prooflayer.verification.domain.Answer;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.Question;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "evidence")
public class Evidence extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_session_id", nullable = false, updatable = false)
    private AssessmentSession assessmentSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false, updatable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_id", nullable = false, updatable = false)
    private Answer answer;

    @Column(name = "skill_name", nullable = false, updatable = false)
    private String skillName;

    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_type", nullable = false, updatable = false)
    private EvidenceType evidenceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_strength", nullable = false, updatable = false)
    private EvidenceStrength evidenceStrength;

    @Column(name = "evidence_text", nullable = false, updatable = false)
    private String evidenceText;

    protected Evidence() {
    }

    public Evidence(
            AssessmentSession assessmentSession,
            Question question,
            Answer answer,
            String skillName,
            EvidenceType evidenceType,
            EvidenceStrength evidenceStrength,
            String evidenceText
    ) {
        this.assessmentSession = assessmentSession;
        this.question = question;
        this.answer = answer;
        this.skillName = skillName;
        this.evidenceType = evidenceType;
        this.evidenceStrength = evidenceStrength;
        this.evidenceText = evidenceText;
    }

    public AssessmentSession getAssessmentSession() {
        return assessmentSession;
    }

    public Question getQuestion() {
        return question;
    }

    public Answer getAnswer() {
        return answer;
    }

    public String getSkillName() {
        return skillName;
    }

    public EvidenceType getEvidenceType() {
        return evidenceType;
    }

    public EvidenceStrength getEvidenceStrength() {
        return evidenceStrength;
    }

    public String getEvidenceText() {
        return evidenceText;
    }
}
