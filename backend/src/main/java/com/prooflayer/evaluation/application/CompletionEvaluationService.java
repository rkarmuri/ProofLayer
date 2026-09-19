package com.prooflayer.evaluation.application;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.FeedbackFixture;
import com.prooflayer.ai.fixtures.RecruiterReportFixture;
import com.prooflayer.ai.fixtures.SkillAssessmentsFixture;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.infrastructure.SkillAssessmentRepository;
import com.prooflayer.feedback.domain.CandidateFeedback;
import com.prooflayer.feedback.domain.FeedbackKind;
import com.prooflayer.feedback.infrastructure.CandidateFeedbackRepository;
import com.prooflayer.reporting.domain.HighlightKind;
import com.prooflayer.reporting.domain.InterviewFocusItem;
import com.prooflayer.reporting.domain.ReportHighlight;
import com.prooflayer.reporting.domain.VerificationReportSummary;
import com.prooflayer.reporting.infrastructure.InterviewFocusItemRepository;
import com.prooflayer.reporting.infrastructure.ReportHighlightRepository;
import com.prooflayer.reporting.infrastructure.VerificationReportSummaryRepository;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.triage.application.TriageService;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.VerificationRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CompletionEvaluationService {

    private final AiProvider aiProvider;
    private final SkillMapItemRepository skillMapItemRepository;
    private final SkillAssessmentRepository skillAssessmentRepository;
    private final EvidenceRepository evidenceRepository;
    private final CandidateFeedbackRepository candidateFeedbackRepository;
    private final VerificationReportSummaryRepository summaryRepository;
    private final ReportHighlightRepository highlightRepository;
    private final InterviewFocusItemRepository interviewFocusItemRepository;
    private final TriageService triageService;

    public CompletionEvaluationService(
            AiProvider aiProvider,
            SkillMapItemRepository skillMapItemRepository,
            SkillAssessmentRepository skillAssessmentRepository,
            EvidenceRepository evidenceRepository,
            CandidateFeedbackRepository candidateFeedbackRepository,
            VerificationReportSummaryRepository summaryRepository,
            ReportHighlightRepository highlightRepository,
            InterviewFocusItemRepository interviewFocusItemRepository,
            TriageService triageService
    ) {
        this.aiProvider = aiProvider;
        this.skillMapItemRepository = skillMapItemRepository;
        this.skillAssessmentRepository = skillAssessmentRepository;
        this.evidenceRepository = evidenceRepository;
        this.candidateFeedbackRepository = candidateFeedbackRepository;
        this.summaryRepository = summaryRepository;
        this.highlightRepository = highlightRepository;
        this.interviewFocusItemRepository = interviewFocusItemRepository;
        this.triageService = triageService;
    }

    @Transactional
    public void persistCompletionArtifacts(AssessmentSession session) {
        VerificationRequest verification = session.getVerificationRequest();
        if (summaryRepository.existsById(verification.getId())) {
            return;
        }

        SkillAssessmentsFixture assessments = aiProvider.generateStructured(
                AiOperation.MATCH_CLAIMS_TO_REQUIREMENTS,
                verification,
                SkillAssessmentsFixture.class
        );
        List<Evidence> evidence = evidenceRepository.findByAssessmentSessionId(session.getId());
        int index = 0;
        for (SkillAssessmentsFixture.SkillAssessmentFixture row : assessments.assessments()) {
            SkillMapItem skill = skillMapItemRepository
                    .findByJobIdAndSkillNameIgnoreCase(verification.getJob().getId(), row.skillName())
                    .orElseThrow();
            SkillAssessment assessment = skillAssessmentRepository.save(new SkillAssessment(
                    verification,
                    skill,
                    row.resumeClaim(),
                    row.demonstratedLevel(),
                    row.confidence(),
                    row.status()
            ));
            Set<Evidence> linked = evidence.stream()
                    .filter(item -> item.getSkillName().equalsIgnoreCase(row.skillName()))
                    .collect(Collectors.toSet());
            assessment.replaceSupportingEvidence(linked);
            index++;
        }

        FeedbackFixture feedbackFixture = aiProvider.generateStructured(
                AiOperation.GENERATE_CANDIDATE_FEEDBACK,
                session,
                FeedbackFixture.class
        );
        CandidateFeedback feedback = new CandidateFeedback(session);
        int glowSequence = 1;
        for (String glow : feedbackFixture.glows()) {
            feedback.addItem(FeedbackKind.GLOW, glowSequence++, glow);
        }
        int growSequence = 1;
        for (String grow : feedbackFixture.grows()) {
            feedback.addItem(FeedbackKind.GROW, growSequence++, grow);
        }
        candidateFeedbackRepository.save(feedback);

        RecruiterReportFixture report = aiProvider.generateStructured(
                AiOperation.GENERATE_RECRUITER_SUMMARY,
                verification,
                RecruiterReportFixture.class
        );
        summaryRepository.save(new VerificationReportSummary(verification, report.overallEvidence()));
        int strengthSequence = 1;
        for (String strength : report.strengths()) {
            highlightRepository.save(new ReportHighlight(verification, HighlightKind.STRENGTH, strengthSequence++, strength));
        }
        int gapSequence = 1;
        for (String gap : report.gaps()) {
            highlightRepository.save(new ReportHighlight(verification, HighlightKind.GAP, gapSequence++, gap));
        }
        int focusSequence = 1;
        for (String focus : report.interviewFocus()) {
            interviewFocusItemRepository.save(new InterviewFocusItem(verification, focusSequence++, focus));
        }
        triageService.assessCompletedSession(session);
    }
}
