package com.prooflayer.feedback.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "candidate_feedback_items")
public class CandidateFeedbackItem extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_feedback_id", nullable = false)
    private CandidateFeedback feedback;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackKind kind;

    @Column(nullable = false)
    private int sequence;

    @Column(nullable = false)
    private String text;

    protected CandidateFeedbackItem() {
    }

    public CandidateFeedbackItem(CandidateFeedback feedback, FeedbackKind kind, int sequence, String text) {
        this.feedback = feedback;
        this.kind = kind;
        this.sequence = sequence;
        this.text = text;
    }

    public FeedbackKind getKind() {
        return kind;
    }

    public int getSequence() {
        return sequence;
    }

    public String getText() {
        return text;
    }
}
