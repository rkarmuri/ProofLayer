package com.prooflayer.evaluation.application;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.FeedbackFixture;
import com.prooflayer.ai.fixtures.RecruiterReportFixture;
import com.prooflayer.ai.fixtures.SkillAssessmentsFixture;
import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evaluation.infrastructure.SkillAssessmentRepository;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.feedback.domain.CandidateFeedback;
import com.prooflayer.feedback.infrastructure.CandidateFeedbackRepository;
import com.prooflayer.reporting.domain.HighlightKind;
import com.prooflayer.reporting.domain.InterviewFocusItem;
import com.prooflayer.reporting.domain.OverallEvidence;
import com.prooflayer.reporting.domain.ReportHighlight;
import com.prooflayer.reporting.domain.VerificationReportSummary;
import com.prooflayer.reporting.infrastructure.InterviewFocusItemRepository;
import com.prooflayer.reporting.infrastructure.ReportHighlightRepository;
import com.prooflayer.reporting.infrastructure.VerificationReportSummaryRepository;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.support.Entities;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.VerificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class CompletionEvaluationServiceTest {

    @Mock
    private AiProvider aiProvider;
    @Mock
    private SkillMapItemRepository skillMapItemRepository;
    @Mock
    private SkillAssessmentRepository skillAssessmentRepository;
    @Mock
    private EvidenceRepository evidenceRepository;
    @Mock
    private CandidateFeedbackRepository candidateFeedbackRepository;
    @Mock
    private VerificationReportSummaryRepository summaryRepository;
    @Mock
    private ReportHighlightRepository highlightRepository;
    @Mock
    private InterviewFocusItemRepository interviewFocusItemRepository;
    @Mock
    private com.prooflayer.triage.application.TriageService triageService;
    @InjectMocks
    private CompletionEvaluationService completionEvaluationService;

    @Test
    void doesNothingWhenReportSummaryAlreadyExists() {
        AssessmentSession session = session();
        when(summaryRepository.existsById(session.getVerificationRequest().getId())).thenReturn(true);

        completionEvaluationService.persistCompletionArtifacts(session);

        verify(aiProvider, never()).generateStructured(any(), any(), any());
        verify(skillAssessmentRepository, never()).save(any());
        verify(triageService, never()).assessCompletedSession(any());
    }

    @Test
    void notAssessedRemainsNotAssessedAndDoesNotBecomeFailed() {
        AssessmentSession session = session();
        VerificationRequest verification = session.getVerificationRequest();
        SkillMapItem kafka = Entities.skill(verification.getJob(), "Kafka");
        when(summaryRepository.existsById(verification.getId())).thenReturn(false);
        when(aiProvider.generateStructured(
                eq(AiOperation.MATCH_CLAIMS_TO_REQUIREMENTS),
                eq(verification),
                eq(SkillAssessmentsFixture.class)
        )).thenReturn(new SkillAssessmentsFixture(List.of(new SkillAssessmentsFixture.SkillAssessmentFixture(
                "Kafka",
                "Not claimed",
                DemonstratedLevel.NOT_ASSESSED,
                EvidenceConfidence.NONE,
                SkillAssessmentStatus.NOT_ASSESSED
        ))));
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(verification.getJob().getId(), "Kafka"))
                .thenReturn(Optional.of(kafka));
        when(evidenceRepository.findByAssessmentSessionId(session.getId())).thenReturn(List.of());
        when(skillAssessmentRepository.save(any(SkillAssessment.class))).thenAnswer(invocation -> {
            SkillAssessment assessment = invocation.getArgument(0);
            setField(assessment, "id", UUID.randomUUID());
            return assessment;
        });
        stubFeedbackAndReport(session, verification);

        completionEvaluationService.persistCompletionArtifacts(session);

        ArgumentCaptor<SkillAssessment> captor = ArgumentCaptor.forClass(SkillAssessment.class);
        verify(skillAssessmentRepository).save(captor.capture());
        SkillAssessment assessment = captor.getValue();
        assertThat(assessment.getStatus()).isEqualTo(SkillAssessmentStatus.NOT_ASSESSED);
        assertThat(assessment.getDemonstratedLevel()).isEqualTo(DemonstratedLevel.NOT_ASSESSED);
        assertThat(assessment.getConfidence()).isEqualTo(EvidenceConfidence.NONE);
        assertThat(assessment.getSupportingEvidence()).isEmpty();
    }

    @Test
    void weakEvidenceOnOneSkillDoesNotRewriteAnotherSkillLevelOrConfidence() {
        AssessmentSession session = session();
        VerificationRequest verification = session.getVerificationRequest();
        SkillMapItem java = Entities.skill(verification.getJob(), "Java");
        SkillMapItem postgres = Entities.skill(verification.getJob(), "PostgreSQL");
        var question = Entities.question(session, 1, "Java");
        var answer = Entities.answer(session, question, "answer");
        Evidence javaEvidence = Entities.evidence(session, question, answer, "Java");
        Evidence weakPostgres = Entities.evidence(session, question, answer, "PostgreSQL");

        when(summaryRepository.existsById(verification.getId())).thenReturn(false);
        when(aiProvider.generateStructured(
                eq(AiOperation.MATCH_CLAIMS_TO_REQUIREMENTS),
                eq(verification),
                eq(SkillAssessmentsFixture.class)
        )).thenReturn(new SkillAssessmentsFixture(List.of(
                new SkillAssessmentsFixture.SkillAssessmentFixture(
                        "Java",
                        "Claimed Java",
                        DemonstratedLevel.DEMONSTRATED,
                        EvidenceConfidence.HIGH,
                        SkillAssessmentStatus.VERIFIED
                ),
                new SkillAssessmentsFixture.SkillAssessmentFixture(
                        "PostgreSQL",
                        "Claimed SQL",
                        DemonstratedLevel.LIMITED_EVIDENCE,
                        EvidenceConfidence.LOW,
                        SkillAssessmentStatus.INSUFFICIENT_EVIDENCE
                )
        )));
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(verification.getJob().getId(), "Java"))
                .thenReturn(Optional.of(java));
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(verification.getJob().getId(), "PostgreSQL"))
                .thenReturn(Optional.of(postgres));
        when(evidenceRepository.findByAssessmentSessionId(session.getId())).thenReturn(List.of(javaEvidence, weakPostgres));
        when(skillAssessmentRepository.save(any(SkillAssessment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        stubFeedbackAndReport(session, verification);

        completionEvaluationService.persistCompletionArtifacts(session);

        ArgumentCaptor<SkillAssessment> captor = ArgumentCaptor.forClass(SkillAssessment.class);
        verify(skillAssessmentRepository, times(2)).save(captor.capture());
        SkillAssessment javaAssessment = captor.getAllValues().getFirst();
        SkillAssessment postgresAssessment = captor.getAllValues().get(1);
        assertThat(javaAssessment.getDemonstratedLevel()).isEqualTo(DemonstratedLevel.DEMONSTRATED);
        assertThat(javaAssessment.getConfidence()).isEqualTo(EvidenceConfidence.HIGH);
        assertThat(javaAssessment.getStatus()).isEqualTo(SkillAssessmentStatus.VERIFIED);
        assertThat(javaAssessment.getSupportingEvidence()).containsExactly(javaEvidence);
        assertThat(postgresAssessment.getDemonstratedLevel()).isEqualTo(DemonstratedLevel.LIMITED_EVIDENCE);
        assertThat(postgresAssessment.getSupportingEvidence()).containsExactly(weakPostgres);
    }

    @Test
    void persistsFeedbackHighlightsAndSummaryFromFixtures() {
        AssessmentSession session = session();
        VerificationRequest verification = session.getVerificationRequest();
        when(summaryRepository.existsById(verification.getId())).thenReturn(false);
        when(aiProvider.generateStructured(
                eq(AiOperation.MATCH_CLAIMS_TO_REQUIREMENTS),
                eq(verification),
                eq(SkillAssessmentsFixture.class)
        )).thenReturn(new SkillAssessmentsFixture(List.of()));
        when(evidenceRepository.findByAssessmentSessionId(session.getId())).thenReturn(List.of());
        stubFeedbackAndReport(session, verification);

        completionEvaluationService.persistCompletionArtifacts(session);

        ArgumentCaptor<CandidateFeedback> feedbackCaptor = ArgumentCaptor.forClass(CandidateFeedback.class);
        verify(candidateFeedbackRepository).save(feedbackCaptor.capture());
        assertThat(feedbackCaptor.getValue().getItems()).hasSize(2);
        verify(summaryRepository).save(any(VerificationReportSummary.class));
        ArgumentCaptor<ReportHighlight> highlightCaptor = ArgumentCaptor.forClass(ReportHighlight.class);
        verify(highlightRepository, times(2)).save(highlightCaptor.capture());
        assertThat(highlightCaptor.getAllValues())
                .extracting(ReportHighlight::getKind)
                .containsExactly(HighlightKind.STRENGTH, HighlightKind.GAP);
        verify(interviewFocusItemRepository).save(any(InterviewFocusItem.class));
        verify(triageService).assessCompletedSession(session);
    }

    private void stubFeedbackAndReport(AssessmentSession session, VerificationRequest verification) {
        when(aiProvider.generateStructured(eq(AiOperation.GENERATE_CANDIDATE_FEEDBACK), eq(session), eq(FeedbackFixture.class)))
                .thenReturn(new FeedbackFixture(List.of("Clear DI explanation"), List.of("Go deeper on pooling")));
        when(aiProvider.generateStructured(eq(AiOperation.GENERATE_RECRUITER_SUMMARY), eq(verification), eq(RecruiterReportFixture.class)))
                .thenReturn(new RecruiterReportFixture(
                        OverallEvidence.MODERATE,
                        List.of("Strong Java"),
                        List.of("Limited Postgres"),
                        List.of("Ask about connection pooling")
                ));
    }

    private AssessmentSession session() {
        var job = Entities.job();
        var candidate = Entities.candidate();
        VerificationRequest verification = Entities.verification(job, candidate, Entities.resume(candidate));
        return Entities.session(verification, AssessmentSessionStatus.IN_PROGRESS);
    }
}
