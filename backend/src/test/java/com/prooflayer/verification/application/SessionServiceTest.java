package com.prooflayer.verification.application;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.EvidenceFixture;
import com.prooflayer.api.dto.ApiDtos.SubmitAnswerRequest;
import com.prooflayer.evaluation.application.CompletionEvaluationService;
import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.domain.EvidenceStrength;
import com.prooflayer.evidence.domain.EvidenceType;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.shared.api.ConflictException;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.support.Entities;
import com.prooflayer.verification.domain.Answer;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import com.prooflayer.verification.infrastructure.AnswerRepository;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.QuestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private AssessmentSessionRepository assessmentSessionRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private AnswerRepository answerRepository;
    @Mock
    private EvidenceRepository evidenceRepository;
    @Mock
    private AiProvider aiProvider;
    @Mock
    private CompletionEvaluationService completionEvaluationService;
    @InjectMocks
    private SessionService sessionService;

    @Test
    void consentMovesCreatedToConsented() {
        AssessmentSession session = graph(AssessmentSessionStatus.CREATED).session;
        when(assessmentSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));

        assertThat(sessionService.consent(session.getId()).status()).isEqualTo(AssessmentSessionStatus.CONSENTED);
    }

    @Test
    void consentIsIdempotentWhenAlreadyConsented() {
        AssessmentSession session = graph(AssessmentSessionStatus.CONSENTED).session;
        when(assessmentSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));

        assertThat(sessionService.consent(session.getId()).status()).isEqualTo(AssessmentSessionStatus.CONSENTED);
    }

    @ParameterizedTest
    @EnumSource(value = AssessmentSessionStatus.class, names = {"CREATED", "CONSENTED"}, mode = EnumSource.Mode.EXCLUDE)
    void consentRejectsStatusesOtherThanCreatedOrConsented(AssessmentSessionStatus status) {
        AssessmentSession session = graph(status).session;
        when(assessmentSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.consent(session.getId())).isInstanceOf(ConflictException.class);
    }

    @Test
    void startWalksConsentedThroughDeviceReadyStartedAndInProgress() {
        Graph graph = graph(AssessmentSessionStatus.CONSENTED);
        graph.verification.updateStatus(VerificationRequestStatus.INVITED);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));

        var response = sessionService.start(graph.session.getId());

        assertThat(response.status()).isEqualTo(AssessmentSessionStatus.IN_PROGRESS);
        assertThat(response.startedAt()).isNotNull();
        assertThat(response.sessionMode()).isEqualTo(SessionMode.VIDEO_EVIDENCE_LIMITED);
        assertThat(response.sessionMode()).isNotEqualTo(SessionMode.VIDEO_STANDARD);
        assertThat(graph.verification.getStatus()).isEqualTo(VerificationRequestStatus.IN_PROGRESS);
        assertThat(response.mockSession()).isTrue();
        assertThat(response.mockNotice()).isEqualTo(SessionService.MOCK_NOTICE);
    }

    @ParameterizedTest
    @EnumSource(value = AssessmentSessionStatus.class, names = {"STARTED", "IN_PROGRESS"})
    void startIsIdempotentOnceSessionHasStarted(AssessmentSessionStatus status) {
        AssessmentSession session = graph(status).session;
        when(assessmentSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));

        assertThat(sessionService.start(session.getId()).status()).isEqualTo(status);
    }

    @ParameterizedTest
    @EnumSource(
            value = AssessmentSessionStatus.class,
            names = {"CREATED", "DEVICE_READY", "COMPLETED", "EXPIRED", "CANCELLED", "FAILED_TECHNICAL"}
    )
    void startRejectsWhenNotConsentedOrAlreadyStarted(AssessmentSessionStatus status) {
        AssessmentSession session = graph(status).session;
        when(assessmentSessionRepository.findById(session.getId())).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.start(session.getId())).isInstanceOf(ConflictException.class);
    }

    @Test
    void validAnswerPersistsEvidenceTracedToQuestionAnswerAndSkill() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        stubSessionAndQuestion(graph);
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(false);
        when(answerRepository.save(any(Answer.class))).thenAnswer(this::persistAnswer);
        when(aiProvider.generateStructured(eq(AiOperation.EVALUATE_ANSWER), eq(graph.question), eq(EvidenceFixture.class)))
                .thenReturn(new EvidenceFixture(Map.of("1", List.of(new EvidenceFixture.Item(
                        "Java",
                        EvidenceType.DIRECT_CORRECTNESS,
                        EvidenceStrength.STRONG,
                        "Explained DI",
                        DemonstratedLevel.DEMONSTRATED,
                        EvidenceConfidence.HIGH
                )))));

        var response = sessionService.submitAnswer(
                graph.session.getId(),
                graph.question.getId(),
                new SubmitAnswerRequest("Dependency injection inverts control.", 20)
        );

        ArgumentCaptor<Evidence> evidenceCaptor = ArgumentCaptor.forClass(Evidence.class);
        verify(evidenceRepository).save(evidenceCaptor.capture());
        Evidence evidence = evidenceCaptor.getValue();
        assertThat(evidence.getQuestion().getId()).isEqualTo(graph.question.getId());
        assertThat(evidence.getAnswer().getId()).isEqualTo(response.id());
        assertThat(evidence.getSkillName()).isEqualTo("Java");
        assertThat(evidence.getEvidenceType()).isEqualTo(EvidenceType.DIRECT_CORRECTNESS);
        assertThat(response.answerText()).contains("inverts control");
    }

    @Test
    void duplicateAnswerIsRejectedAndLeavesSubmissionImmutable() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        stubSessionAndQuestion(graph);
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(true);

        assertThatThrownBy(() -> sessionService.submitAnswer(
                graph.session.getId(),
                graph.question.getId(),
                new SubmitAnswerRequest("second try", 5)
        )).isInstanceOf(ConflictException.class)
                .hasMessageContaining("already submitted");
        verify(answerRepository, never()).save(any());
    }

    @Test
    void answerBeforeSessionStartsIsRejected() {
        Graph graph = graph(AssessmentSessionStatus.CONSENTED);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));

        assertThatThrownBy(() -> sessionService.submitAnswer(
                graph.session.getId(),
                graph.question.getId(),
                new SubmitAnswerRequest("too early", 5)
        )).isInstanceOf(ConflictException.class)
                .hasMessageContaining("in progress");
    }

    @Test
    void answerAfterCompletionIsRejected() {
        Graph graph = graph(AssessmentSessionStatus.COMPLETED);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));

        assertThatThrownBy(() -> sessionService.submitAnswer(
                graph.session.getId(),
                graph.question.getId(),
                new SubmitAnswerRequest("too late", 5)
        )).isInstanceOf(ConflictException.class)
                .hasMessageContaining("completed");
    }

    @Test
    void answerForQuestionFromAnotherSessionIsRejected() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        Graph other = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findById(other.question.getId())).thenReturn(Optional.of(other.question));

        assertThatThrownBy(() -> sessionService.submitAnswer(
                graph.session.getId(),
                other.question.getId(),
                new SubmitAnswerRequest("wrong session", 5)
        )).isInstanceOf(ConflictException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void firstSkipStoresNoEvidenceAndDoesNotFailTheSession() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        stubSessionAndQuestion(graph);
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(false);
        when(answerRepository.save(any(Answer.class))).thenAnswer(this::persistAnswer);

        var response = sessionService.skip(graph.session.getId(), graph.question.getId());

        ArgumentCaptor<Evidence> evidenceCaptor = ArgumentCaptor.forClass(Evidence.class);
        verify(evidenceRepository).save(evidenceCaptor.capture());
        Evidence evidence = evidenceCaptor.getValue();
        assertThat(response.answerText()).isEqualTo(SessionService.SKIPPED_ANSWER);
        assertThat(evidence.getEvidenceType()).isEqualTo(EvidenceType.NO_EVIDENCE);
        assertThat(evidence.getEvidenceStrength()).isEqualTo(EvidenceStrength.NONE);
        assertThat(evidence.getSkillName()).isEqualTo("Unspecified");
        assertThat(graph.session.getStatus()).isEqualTo(AssessmentSessionStatus.IN_PROGRESS);
        verify(aiProvider, never()).generateStructured(any(), any(), any());
    }

    @Test
    void secondSkipIsRejectedAsDuplicateAnswerNotAsFailedSession() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        stubSessionAndQuestion(graph);
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(true);

        assertThatThrownBy(() -> sessionService.skip(graph.session.getId(), graph.question.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already submitted");
        assertThat(graph.session.getStatus()).isNotEqualTo(AssessmentSessionStatus.FAILED_TECHNICAL);
    }

    @Test
    void skipCurrentQuestionWhenQuestionIdIsOmitted() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(graph.session.getId()))
                .thenReturn(List.of(graph.question));
        when(questionRepository.findById(graph.question.getId())).thenReturn(Optional.of(graph.question));
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(false);
        when(answerRepository.save(any(Answer.class))).thenAnswer(this::persistAnswer);

        sessionService.skip(graph.session.getId(), null);

        verify(evidenceRepository).save(any(Evidence.class));
    }

    @Test
    void submitCurrentAnswerUsesFirstUnansweredQuestion() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(graph.session.getId()))
                .thenReturn(List.of(graph.question));
        when(questionRepository.findById(graph.question.getId())).thenReturn(Optional.of(graph.question));
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(false);
        when(answerRepository.save(any(Answer.class))).thenAnswer(this::persistAnswer);
        when(aiProvider.generateStructured(eq(AiOperation.EVALUATE_ANSWER), eq(graph.question), eq(EvidenceFixture.class)))
                .thenReturn(new EvidenceFixture(Map.of()));

        var response = sessionService.submitCurrentAnswer(
                graph.session.getId(),
                new SubmitAnswerRequest("an answer", 8)
        );

        assertThat(response.questionId()).isEqualTo(graph.question.getId());
    }

    @Test
    void completeRequiresEveryQuestionAnsweredThenPersistsArtifacts() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(graph.session.getId()))
                .thenReturn(List.of(graph.question));
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(true);

        var response = sessionService.complete(graph.session.getId());

        assertThat(response.status()).isEqualTo(AssessmentSessionStatus.COMPLETED);
        assertThat(response.completedAt()).isNotNull();
        assertThat(graph.verification.getStatus()).isEqualTo(VerificationRequestStatus.COMPLETED);
        verify(completionEvaluationService).persistCompletionArtifacts(graph.session);
    }

    @Test
    void completeRejectsWhenQuestionsRemainUnanswered() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(graph.session.getId()))
                .thenReturn(List.of(graph.question));
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(false);

        assertThatThrownBy(() -> sessionService.complete(graph.session.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("answered or skipped");
        verify(completionEvaluationService, never()).persistCompletionArtifacts(any());
    }

    @Test
    void completeRejectsAlreadyCompletedSession() {
        Graph graph = graph(AssessmentSessionStatus.COMPLETED);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));

        assertThatThrownBy(() -> sessionService.complete(graph.session.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already completed");
    }

    @Test
    void completeRejectsWhenNotInProgress() {
        Graph graph = graph(AssessmentSessionStatus.CONSENTED);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));

        assertThatThrownBy(() -> sessionService.complete(graph.session.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void currentQuestionReturnsFirstUnanswered() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(graph.session.getId()))
                .thenReturn(List.of(graph.question));
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(false);

        var response = sessionService.currentQuestion(graph.session.getId());

        assertThat(response.id()).isEqualTo(graph.question.getId());
        assertThat(response.sessionComplete()).isFalse();
        assertThat(response.totalQuestions()).isEqualTo(1);
    }

    @Test
    void currentQuestionReportsCompleteWhenNoneRemain() {
        Graph graph = graph(AssessmentSessionStatus.COMPLETED);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(graph.session.getId()))
                .thenReturn(List.of(graph.question));
        when(answerRepository.existsByQuestionId(graph.question.getId())).thenReturn(true);

        var response = sessionService.currentQuestion(graph.session.getId());

        assertThat(response.id()).isNull();
        assertThat(response.sessionComplete()).isTrue();
        assertThat(response.sequence()).isEqualTo(1);
    }

    @Test
    void getThrowsWhenSessionMissing() {
        UUID id = UUID.randomUUID();
        when(assessmentSessionRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> sessionService.get(id)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void missingQuestionIsNotFound() {
        Graph graph = graph(AssessmentSessionStatus.IN_PROGRESS);
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findById(graph.question.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.submitAnswer(
                graph.session.getId(),
                graph.question.getId(),
                new SubmitAnswerRequest("text", 1)
        )).isInstanceOf(NotFoundException.class);
    }

    private void stubSessionAndQuestion(Graph graph) {
        when(assessmentSessionRepository.findById(graph.session.getId())).thenReturn(Optional.of(graph.session));
        when(questionRepository.findById(graph.question.getId())).thenReturn(Optional.of(graph.question));
    }

    private Answer persistAnswer(org.mockito.invocation.InvocationOnMock invocation) {
        Answer answer = invocation.getArgument(0);
        setField(answer, "id", UUID.randomUUID());
        return answer;
    }

    private Graph graph(AssessmentSessionStatus status) {
        var job = Entities.job();
        var candidate = Entities.candidate();
        VerificationRequest verification = Entities.verification(job, candidate, Entities.resume(candidate));
        AssessmentSession session = Entities.session(verification, status);
        Question question = Entities.question(session, 1, "Java");
        return new Graph(verification, session, question);
    }

    private record Graph(VerificationRequest verification, AssessmentSession session, Question question) {
    }
}
