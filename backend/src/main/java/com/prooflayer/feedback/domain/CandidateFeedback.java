package com.prooflayer.feedback.domain;

import com.prooflayer.shared.domain.IdentifiedEntity;
import com.prooflayer.verification.domain.AssessmentSession;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "candidate_feedback")
public class CandidateFeedback extends IdentifiedEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_session_id", nullable = false, unique = true)
    private AssessmentSession assessmentSession;

    @OneToMany(mappedBy = "feedback", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequence ASC")
    private List<CandidateFeedbackItem> items = new ArrayList<>();

    protected CandidateFeedback() {
    }

    public CandidateFeedback(AssessmentSession assessmentSession) {
        this.assessmentSession = assessmentSession;
    }

    public AssessmentSession getAssessmentSession() {
        return assessmentSession;
    }

    public List<CandidateFeedbackItem> getItems() {
        return items;
    }

    public void addItem(FeedbackKind kind, int sequence, String text) {
        items.add(new CandidateFeedbackItem(this, kind, sequence, text));
    }
}
