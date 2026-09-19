package com.prooflayer.reporting.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import com.prooflayer.verification.domain.VerificationRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "interview_focus_items")
public class InterviewFocusItem extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_request_id", nullable = false)
    private VerificationRequest verificationRequest;

    @Column(nullable = false)
    private int sequence;

    @Column(nullable = false)
    private String text;

    protected InterviewFocusItem() {
    }

    public InterviewFocusItem(VerificationRequest verificationRequest, int sequence, String text) {
        this.verificationRequest = verificationRequest;
        this.sequence = sequence;
        this.text = text;
    }

    public int getSequence() {
        return sequence;
    }

    public String getText() {
        return text;
    }
}
