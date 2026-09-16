package com.prooflayer.reporting.application;

import com.prooflayer.api.dto.ApiDtos.EvidenceResponse;
import com.prooflayer.api.dto.ApiDtos.FeedbackResponse;
import com.prooflayer.api.dto.ApiDtos.RecruiterDecisionRequest;
import com.prooflayer.api.dto.ApiDtos.RecruiterReportResponse;
import com.prooflayer.api.dto.ApiDtos.SkillMatrixRow;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.infrastructure.SkillAssessmentRepository;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.feedback.domain.CandidateFeedback;
import com.prooflayer.feedback.domain.FeedbackKind;
import com.prooflayer.feedback.infrastructure.CandidateFeedbackRepository;
import com.prooflayer.recruiter.domain.RecruiterDecision;
import com.prooflayer.recruiter.infrastructure.RecruiterDecisionRepository;
import com.prooflayer.reporting.domain.HighlightKind;
import com.prooflayer.reporting.domain.InterviewFocusItem;
import com.prooflayer.reporting.domain.ReportHighlight;
import com.prooflayer.reporting.domain.VerificationReportSummary;
import com.prooflayer.reporting.infrastructure.InterviewFocusItemRepository;
import com.prooflayer.reporting.infrastructure.ReportHighlightRepository;
import com.prooflayer.reporting.infrastructure.VerificationReportSummaryRepository;
import com.prooflayer.shared.api.ConflictException;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.VerificationRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReportService {

    private final VerificationRequestRepository verificationRequestRepository;
    private final AssessmentSessionRepository assessmentSessionRepository;
    private final VerificationReportSummaryRepository summaryRepository;
    private final ReportHighlightRepository highlightRepository;
    private final InterviewFocusItemRepository interviewFocusItemRepository;
    private final SkillAssessmentRepository skillAssessmentRepository;
    private final EvidenceRepository evidenceRepository;
    private final CandidateFeedbackRepository candidateFeedbackRepository;
    private final RecruiterDecisionRepository recruiterDecisionRepository;

    public ReportService(
            VerificationRequestRepository verificationRequestRepository,
            AssessmentSessionRepository assessmentSessionRepository,
            VerificationReportSummaryRepository summaryRepository,
            ReportHighlightRepository highlightRepository,
            InterviewFocusItemRepository interviewFocusItemRepository,
            SkillAssessmentRepository skillAssessmentRepository,
            EvidenceRepository evidenceRepository,
            CandidateFeedbackRepository candidateFeedbackRepository,
            RecruiterDecisionRepository recruiterDecisionRepository
    ) {
        this.verificationRequestRepository = verificationRequestRepository;
        this.assessmentSessionRepository = assessmentSessionRepository;
        this.summaryRepository = summaryRepository;
        this.highlightRepository = highlightRepository;
        this.interviewFocusItemRepository = interviewFocusItemRepository;
        this.skillAssessmentRepository = skillAssessmentRepository;
        this.evidenceRepository = evidenceRepository;
        this.candidateFeedbackRepository = candidateFeedbackRepository;
        this.recruiterDecisionRepository = recruiterDecisionRepository;
    }

    @Transactional(readOnly = true)
    public RecruiterReportResponse getReport(UUID verificationId) {
        VerificationRequest verification = verificationRequestRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        AssessmentSession session = assessmentSessionRepository.findByVerificationRequestId(verificationId)
                .orElseThrow(() -> new NotFoundException("Session not found"));
        if (session.getStatus() != AssessmentSessionStatus.COMPLETED) {
            throw new ConflictException("Report is available only after the session is completed");
        }
        VerificationReportSummary summary = summaryRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Report summary not found"));
        List<ReportHighlight> highlights = highlightRepository.findByVerificationRequestIdOrderBySequenceAsc(verificationId);
        List<InterviewFocusItem> focus = interviewFocusItemRepository.findByVerificationRequestIdOrderBySequenceAsc(verificationId);
        List<SkillAssessment> assessments = skillAssessmentRepository.findByVerificationRequestId(verificationId);
        List<Evidence> evidence = evidenceRepository.findByAssessmentSessionId(session.getId());
        RecruiterDecision decision = recruiterDecisionRepository.findByVerificationRequestId(verificationId).orElse(null);

        List<SkillMatrixRow> matrix = assessments.stream()
                .map(assessment -> new SkillMatrixRow(
                        assessment.getSkillMapItem().getSkillName(),
                        assessment.getResumeClaim(),
                        assessment.getDemonstratedLevel(),
                        assessment.getConfidence(),
                        assessment.getStatus(),
                        assessment.getSupportingEvidence().stream().map(Evidence::getId).toList()
                ))
                .toList();

        return new RecruiterReportResponse(
                verification.getId(),
                verification.getCandidate().getName(),
                verification.getJob().getTitle(),
                summary.getOverallEvidence(),
                session.getSessionMode(),
                highlights.stream().filter(item -> item.getKind() == HighlightKind.STRENGTH).map(ReportHighlight::getText).toList(),
                highlights.stream().filter(item -> item.getKind() == HighlightKind.GAP).map(ReportHighlight::getText).toList(),
                matrix,
                focus.stream().map(InterviewFocusItem::getText).toList(),
                evidence.stream().map(ReportService::toEvidence).toList(),
                decision != null ? decision.getDecision() : null,
                decision != null ? decision.getNotes() : null
        );
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getFeedback(UUID sessionId) {
        AssessmentSession session = assessmentSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Session not found"));
        if (session.getStatus() != AssessmentSessionStatus.COMPLETED) {
            throw new ConflictException("Feedback is available only after completion");
        }
        CandidateFeedback feedback = candidateFeedbackRepository.findByAssessmentSessionId(sessionId)
                .orElseThrow(() -> new NotFoundException("Feedback not found"));
        return new FeedbackResponse(
                feedback.getItems().stream().filter(item -> item.getKind() == FeedbackKind.GLOW).map(item -> item.getText()).toList(),
                feedback.getItems().stream().filter(item -> item.getKind() == FeedbackKind.GROW).map(item -> item.getText()).toList()
        );
    }

    @Transactional
    public RecruiterReportResponse recordDecision(UUID verificationId, RecruiterDecisionRequest request) {
        VerificationRequest verification = verificationRequestRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        RecruiterDecision decision = recruiterDecisionRepository.findByVerificationRequestId(verificationId)
                .map(existing -> {
                    existing.update(request.decision(), request.notes());
                    return existing;
                })
                .orElseGet(() -> recruiterDecisionRepository.save(
                        new RecruiterDecision(verification, request.decision(), request.notes())
                ));
        decision.update(request.decision(), request.notes());
        return getReport(verificationId);
    }

    private static EvidenceResponse toEvidence(Evidence evidence) {
        return new EvidenceResponse(
                evidence.getId(),
                evidence.getQuestion().getId(),
                evidence.getAnswer().getId(),
                evidence.getSkillName(),
                evidence.getEvidenceType(),
                evidence.getEvidenceStrength(),
                evidence.getEvidenceText(),
                evidence.getQuestion().getText(),
                evidence.getAnswer().getAnswerText()
        );
    }
}
