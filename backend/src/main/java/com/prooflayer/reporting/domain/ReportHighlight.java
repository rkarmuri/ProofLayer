package com.prooflayer.reporting.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import com.prooflayer.verification.domain.VerificationRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "report_highlights")
public class ReportHighlight extends IdentifiedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "verification_request_id", nullable = false)
    private VerificationRequest verificationRequest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HighlightKind kind;

    @Column(nullable = false)
    private int sequence;

    @Column(nullable = false)
    private String text;

    protected ReportHighlight() {
    }

    public ReportHighlight(VerificationRequest verificationRequest, HighlightKind kind, int sequence, String text) {
        this.verificationRequest = verificationRequest;
        this.kind = kind;
        this.sequence = sequence;
        this.text = text;
    }

    public HighlightKind getKind() {
        return kind;
    }

    public int getSequence() {
        return sequence;
    }

    public String getText() {
        return text;
    }
}
