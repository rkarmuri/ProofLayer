package com.prooflayer.reporting.application;

import com.prooflayer.api.dto.ApiDtos.RecruiterDecisionRequest;
import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evaluation.infrastructure.SkillAssessmentRepository;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.feedback.domain.CandidateFeedback;
import com.prooflayer.feedback.domain.FeedbackKind;
import com.prooflayer.feedback.infrastructure.CandidateFeedbackRepository;
import com.prooflayer.recruiter.domain.RecruiterDecision;
import com.prooflayer.recruiter.domain.RecruiterDecisionType;
import com.prooflayer.recruiter.infrastructure.RecruiterDecisionRepository;
import com.prooflayer.reporting.domain.HighlightKind;
import com.prooflayer.reporting.domain.InterviewFocusItem;
import com.prooflayer.reporting.domain.OverallEvidence;
import com.prooflayer.reporting.domain.ReportHighlight;
import com.prooflayer.reporting.domain.VerificationReportSummary;
import com.prooflayer.reporting.infrastructure.InterviewFocusItemRepository;
import com.prooflayer.reporting.infrastructure.ReportHighlightRepository;
import com.prooflayer.reporting.infrastructure.VerificationReportSummaryRepository;
import com.prooflayer.shared.api.ConflictException;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.support.Entities;
import com.prooflayer.verification.domain.Answer;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.VerificationRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private VerificationRequestRepository verificationRequestRepository;
    @Mock
    private AssessmentSessionRepository assessmentSessionRepository;
    @Mock
    private VerificationReportSummaryRepository summaryRepository;
    @Mock
    private ReportHighlightRepository highlightRepository;
    @Mock
    private InterviewFocusItemRepository interviewFocusItemRepository;
    @Mock
    private SkillAssessmentRepository skillAssessmentRepository;
    @Mock
    private EvidenceRepository evidenceRepository;
    @Mock
    private CandidateFeedbackRepository candidateFeedbackRepository;
    @Mock
    private RecruiterDecisionRepository recruiterDecisionRepository;
    @InjectMocks
    private ReportService reportService;

    @Test
    void reportIsComposedFromPersistedEvidenceAndDoesNotInventRows() {
        Graph graph = completedGraph();
        stubReportSources(graph);
        when(recruiterDecisionRepository.findByVerificationRequestId(graph.verification.getId())).thenReturn(Optional.empty());

        var report = reportService.getReport(graph.verification.getId());

        assertThat(report.evidence()).hasSize(1);
        assertThat(report.evidence().getFirst().id()).isEqualTo(graph.evidence.getId());
        assertThat(report.evidence().getFirst().questionId()).isEqualTo(graph.question.getId());
        assertThat(report.evidence().getFirst().answerId()).isEqualTo(graph.answer.getId());
        assertThat(report.evidence().getFirst().skillName()).isEqualTo("Java");
        assertThat(report.sessionMode()).isEqualTo(SessionMode.VIDEO_EVIDENCE_LIMITED);
        assertThat(report.sessionMode()).isNotEqualTo(SessionMode.VIDEO_STANDARD);
        assertThat(report.skillMatrix()).hasSize(1);
        assertThat(report.skillMatrix().getFirst().status()).isEqualTo(SkillAssessmentStatus.NOT_ASSESSED);
        assertThat(report.skillMatrix().getFirst().demonstratedLevel()).isEqualTo(DemonstratedLevel.NOT_ASSESSED);
        assertThat(report.skillMatrix().getFirst().confidence()).isEqualTo(EvidenceConfidence.NONE);
        assertThat(report.strengths()).containsExactly("Strength from store");
        assertThat(report.gaps()).containsExactly("Gap from store");
        assertThat(report.interviewFocus()).containsExactly("Ask about pooling");
        assertThat(report.decision()).isNull();
        assertThat(report.candidateName()).isEqualTo(graph.verification.getCandidate().getName());
        assertThat(report.roleTitle()).isEqualTo(graph.verification.getJob().getTitle());
    }

    @Test
    void reportUnavailableUntilSessionCompleted() {
        Graph graph = completedGraph();
        graph.session.updateStatus(AssessmentSessionStatus.IN_PROGRESS);
        when(verificationRequestRepository.findById(graph.verification.getId())).thenReturn(Optional.of(graph.verification));
        when(assessmentSessionRepository.findByVerificationRequestId(graph.verification.getId()))
                .thenReturn(Optional.of(graph.session));

        assertThatThrownBy(() -> reportService.getReport(graph.verification.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void feedbackUnavailableUntilCompleted() {
        Graph graph = completedGraph();
        graph.session.updateStatus(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));

        assertThatThrownBy(() -> reportService.getFeedback(graph.session.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void feedbackSplitsGlowsAndGrowsFromPersistedItems() {
        Graph graph = completedGraph();
        CandidateFeedback feedback = new CandidateFeedback(graph.session);
        feedback.addItem(FeedbackKind.GLOW, 1, "Clear explanation");
        feedback.addItem(FeedbackKind.GROW, 1, "More depth on SQL");
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(candidateFeedbackRepository.findByAssessmentSessionId(graph.session.getId())).thenReturn(Optional.of(feedback));

        var response = reportService.getFeedback(graph.session.getId());

        assertThat(response.glows()).containsExactly("Clear explanation");
        assertThat(response.grows()).containsExactly("More depth on SQL");
    }

    @ParameterizedTest
    @EnumSource(RecruiterDecisionType.class)
    void recordDecisionPersistsHumanChoiceWithoutAutoHireOrReject(RecruiterDecisionType decisionType) {
        Graph graph = completedGraph();
        stubReportSources(graph);
        AtomicReference<RecruiterDecision> stored = new AtomicReference<>();
        when(recruiterDecisionRepository.findByVerificationRequestId(graph.verification.getId()))
                .thenAnswer(invocation -> Optional.ofNullable(stored.get()));
        when(recruiterDecisionRepository.save(any(RecruiterDecision.class))).thenAnswer(invocation -> {
            RecruiterDecision decision = invocation.getArgument(0);
            stored.set(decision);
            return decision;
        });

        var report = reportService.recordDecision(
                graph.verification.getId(),
                new RecruiterDecisionRequest(decisionType, "notes")
        );

        verify(recruiterDecisionRepository).save(any(RecruiterDecision.class));
        assertThat(report.decision()).isEqualTo(decisionType);
        assertThat(report.decisionNotes()).isEqualTo("notes");
    }

    @Test
    void recordDecisionUpdatesExistingHumanDecision() {
        Graph graph = completedGraph();
        RecruiterDecision existing = new RecruiterDecision(graph.verification, RecruiterDecisionType.REVIEW, "old");
        stubReportSources(graph);
        when(recruiterDecisionRepository.findByVerificationRequestId(graph.verification.getId()))
                .thenReturn(Optional.of(existing));

        var report = reportService.recordDecision(
                graph.verification.getId(),
                new RecruiterDecisionRequest(RecruiterDecisionType.INTERVIEW, "updated")
        );

        verify(recruiterDecisionRepository, never()).save(any());
        assertThat(existing.getDecision()).isEqualTo(RecruiterDecisionType.INTERVIEW);
        assertThat(existing.getNotes()).isEqualTo("updated");
        assertThat(report.decision()).isEqualTo(RecruiterDecisionType.INTERVIEW);
        assertThat(report.decisionNotes()).isEqualTo("updated");
    }

    @Test
    void getReportThrowsWhenVerificationMissing() {
        UUID id = UUID.randomUUID();
        when(verificationRequestRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> reportService.getReport(id)).isInstanceOf(NotFoundException.class);
    }

    private void stubReportSources(Graph graph) {
        when(verificationRequestRepository.findById(graph.verification.getId())).thenReturn(Optional.of(graph.verification));
        when(assessmentSessionRepository.findByVerificationRequestId(graph.verification.getId()))
                .thenReturn(Optional.of(graph.session));
        when(summaryRepository.findById(graph.verification.getId())).thenReturn(Optional.of(graph.summary));
        when(highlightRepository.findByVerificationRequestIdOrderBySequenceAsc(graph.verification.getId()))
                .thenReturn(List.of(graph.strength, graph.gap));
        when(interviewFocusItemRepository.findByVerificationRequestIdOrderBySequenceAsc(graph.verification.getId()))
                .thenReturn(List.of(graph.focus));
        when(skillAssessmentRepository.findByVerificationRequestId(graph.verification.getId()))
                .thenReturn(List.of(graph.assessment));
        when(evidenceRepository.findByAssessmentSessionId(graph.session.getId())).thenReturn(List.of(graph.evidence));
    }

    private Graph completedGraph() {
        var job = Entities.job();
        var candidate = Entities.candidate();
        VerificationRequest verification = Entities.verification(job, candidate, Entities.resume(candidate));
        AssessmentSession session = Entities.session(verification, AssessmentSessionStatus.COMPLETED);
        Question question = Entities.question(session, 1, "Java");
        Answer answer = Entities.answer(session, question, "DI explanation");
        Evidence evidence = Entities.evidence(session, question, answer, "Java");
        var skill = Entities.skill(job, "Kafka");
        SkillAssessment assessment = Entities.assessment(
                verification,
                skill,
                DemonstratedLevel.NOT_ASSESSED,
                EvidenceConfidence.NONE,
                SkillAssessmentStatus.NOT_ASSESSED
        );
        assessment.replaceSupportingEvidence(Set.of());
        VerificationReportSummary summary = new VerificationReportSummary(verification, OverallEvidence.LIMITED);
        ReportHighlight strength = new ReportHighlight(verification, HighlightKind.STRENGTH, 1, "Strength from store");
        ReportHighlight gap = new ReportHighlight(verification, HighlightKind.GAP, 1, "Gap from store");
        InterviewFocusItem focus = new InterviewFocusItem(verification, 1, "Ask about pooling");
        return new Graph(verification, session, question, answer, evidence, assessment, summary, strength, gap, focus);
    }

    private record Graph(
            VerificationRequest verification,
            AssessmentSession session,
            Question question,
            Answer answer,
            Evidence evidence,
            SkillAssessment assessment,
            VerificationReportSummary summary,
            ReportHighlight strength,
            ReportHighlight gap,
            InterviewFocusItem focus
    ) {
    }
}
