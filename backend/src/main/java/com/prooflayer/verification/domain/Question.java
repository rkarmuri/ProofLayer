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

import java.util.UUID;

@Entity
@Table(name = "questions")
public class Question extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_session_id", nullable = false)
    private AssessmentSession assessmentSession;

    @Column(nullable = false)
    private int sequence;

    @Column(nullable = false)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType questionType;

    @Column(name = "verification_target_reference")
    private UUID verificationTargetReference;

    protected Question() {
    }

    public Question(
            AssessmentSession assessmentSession,
            int sequence,
            String text,
            QuestionType questionType,
            UUID verificationTargetReference
    ) {
        this.assessmentSession = assessmentSession;
        this.sequence = sequence;
        this.text = text;
        this.questionType = questionType;
        this.verificationTargetReference = verificationTargetReference;
    }

    public AssessmentSession getAssessmentSession() {
        return assessmentSession;
    }

    public int getSequence() {
        return sequence;
    }

    public String getText() {
        return text;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public UUID getVerificationTargetReference() {
        return verificationTargetReference;
    }
}
