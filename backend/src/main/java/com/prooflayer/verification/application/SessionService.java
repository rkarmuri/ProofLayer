package com.prooflayer.verification.application;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.EvidenceFixture;
import com.prooflayer.api.dto.ApiDtos.AnswerResponse;
import com.prooflayer.api.dto.ApiDtos.QuestionResponse;
import com.prooflayer.api.dto.ApiDtos.SessionResponse;
import com.prooflayer.api.dto.ApiDtos.SubmitAnswerRequest;
import com.prooflayer.evaluation.application.CompletionEvaluationService;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.domain.EvidenceStrength;
import com.prooflayer.evidence.domain.EvidenceType;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.shared.api.ConflictException;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.verification.domain.Answer;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import com.prooflayer.verification.infrastructure.AnswerRepository;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class SessionService {

    public static final String SKIPPED_ANSWER = "[skipped]";
    public static final String MOCK_NOTICE =
            "Development mock session: camera is not requested and no video evidence is collected.";

    private final AssessmentSessionRepository assessmentSessionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final EvidenceRepository evidenceRepository;
    private final AiProvider aiProvider;
    private final CompletionEvaluationService completionEvaluationService;

    public SessionService(
            AssessmentSessionRepository assessmentSessionRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            EvidenceRepository evidenceRepository,
            AiProvider aiProvider,
            CompletionEvaluationService completionEvaluationService
    ) {
        this.assessmentSessionRepository = assessmentSessionRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.evidenceRepository = evidenceRepository;
        this.aiProvider = aiProvider;
        this.completionEvaluationService = completionEvaluationService;
    }

    @Transactional(readOnly = true)
    public SessionResponse get(UUID sessionId) {
        return toSessionResponse(requireSession(sessionId));
    }

    @Transactional
    public SessionResponse consent(UUID sessionId) {
        AssessmentSession session = requireSession(sessionId);
        if (session.getStatus() == AssessmentSessionStatus.CREATED) {
            session.updateStatus(AssessmentSessionStatus.CONSENTED);
        } else if (session.getStatus() != AssessmentSessionStatus.CONSENTED) {
            throw new ConflictException("Consent is not allowed in status " + session.getStatus());
        }
        return toSessionResponse(session);
    }

    @Transactional
    public SessionResponse start(UUID sessionId) {
        AssessmentSession session = requireSession(sessionId);
        if (session.getStatus() == AssessmentSessionStatus.IN_PROGRESS
                || session.getStatus() == AssessmentSessionStatus.STARTED) {
            return toSessionResponse(session);
        }
        if (session.getStatus() != AssessmentSessionStatus.CONSENTED) {
            throw new ConflictException("Start is not allowed in status " + session.getStatus());
        }
        session.updateStatus(AssessmentSessionStatus.DEVICE_READY);
        session.updateStatus(AssessmentSessionStatus.STARTED);
        session.markStarted(Instant.now());
        session.updateStatus(AssessmentSessionStatus.IN_PROGRESS);
        VerificationRequest verification = session.getVerificationRequest();
        if (verification.getStatus() == VerificationRequestStatus.INVITED
                || verification.getStatus() == VerificationRequestStatus.CREATED) {
            verification.updateStatus(VerificationRequestStatus.IN_PROGRESS);
        }
        return toSessionResponse(session);
    }

    @Transactional(readOnly = true)
    public QuestionResponse currentQuestion(UUID sessionId) {
        AssessmentSession session = requireSession(sessionId);
        List<Question> questions = questions(sessionId);
        return currentQuestionResponse(session, questions);
    }

    @Transactional
    public AnswerResponse submitCurrentAnswer(UUID sessionId, SubmitAnswerRequest request) {
        Question question = currentQuestionEntity(sessionId);
        return persistAnswer(sessionId, question.getId(), request.answerText(), request.durationSeconds(), false);
    }

    @Transactional
    public AnswerResponse submitAnswer(UUID sessionId, UUID questionId, SubmitAnswerRequest request) {
        return persistAnswer(sessionId, questionId, request.answerText(), request.durationSeconds(), false);
    }

    @Transactional
    public AnswerResponse skip(UUID sessionId, UUID questionId) {
        UUID target = questionId != null ? questionId : currentQuestionEntity(sessionId).getId();
        return persistAnswer(sessionId, target, SKIPPED_ANSWER, 0, true);
    }

    @Transactional
    public SessionResponse complete(UUID sessionId) {
        AssessmentSession session = requireSession(sessionId);
        if (session.getStatus() == AssessmentSessionStatus.COMPLETED) {
            throw new ConflictException("Session is already completed");
        }
        if (session.getStatus() != AssessmentSessionStatus.IN_PROGRESS) {
            throw new ConflictException("Session cannot be completed in status " + session.getStatus());
        }
        List<Question> questions = questions(sessionId);
        boolean allAnswered = questions.stream().allMatch(question -> answerRepository.existsByQuestionId(question.getId()));
        if (!allAnswered) {
            throw new ConflictException("All questions must be answered or skipped before completion");
        }
        session.markCompleted(Instant.now());
        session.getVerificationRequest().updateStatus(VerificationRequestStatus.COMPLETED);
        completionEvaluationService.persistCompletionArtifacts(session);
        return toSessionResponse(session);
    }

    private AnswerResponse persistAnswer(
            UUID sessionId,
            UUID questionId,
            String answerText,
            Integer durationSeconds,
            boolean skipped
    ) {
        AssessmentSession session = requireSession(sessionId);
        if (session.getStatus() == AssessmentSessionStatus.COMPLETED) {
            throw new ConflictException("Cannot answer a completed session");
        }
        if (session.getStatus() != AssessmentSessionStatus.IN_PROGRESS) {
            throw new ConflictException("Answers are only accepted while the session is in progress");
        }
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new NotFoundException("Question not found"));
        if (!question.getAssessmentSession().getId().equals(sessionId)) {
            throw new ConflictException("Question does not belong to this session");
        }
        if (answerRepository.existsByQuestionId(question.getId())) {
            throw new ConflictException("Answer already submitted for this question");
        }
        Answer answer = answerRepository.save(new Answer(
                session,
                question,
                answerText,
                Instant.now(),
                durationSeconds,
                session.getSessionMode()
        ));
        persistEvidence(session, question, answer, skipped);
        return new AnswerResponse(answer.getId(), question.getId(), answer.getAnswerText(), answer.getSubmittedAt());
    }

    private void persistEvidence(AssessmentSession session, Question question, Answer answer, boolean skipped) {
        if (skipped) {
            evidenceRepository.save(new Evidence(
                    session,
                    question,
                    answer,
                    "Unspecified",
                    EvidenceType.NO_EVIDENCE,
                    EvidenceStrength.NONE,
                    "Candidate skipped this question. No evidence was collected."
            ));
            return;
        }
        EvidenceFixture fixture = aiProvider.generateStructured(
                AiOperation.EVALUATE_ANSWER,
                question,
                EvidenceFixture.class
        );
        List<EvidenceFixture.Item> items = fixture.bySequence().getOrDefault(String.valueOf(question.getSequence()), List.of());
        for (EvidenceFixture.Item item : items) {
            evidenceRepository.save(new Evidence(
                    session,
                    question,
                    answer,
                    item.skillName(),
                    item.evidenceType(),
                    item.evidenceStrength(),
                    item.evidenceText()
            ));
        }
    }

    private Question currentQuestionEntity(UUID sessionId) {
        return questions(sessionId).stream()
                .filter(question -> !answerRepository.existsByQuestionId(question.getId()))
                .findFirst()
                .orElseThrow(() -> new ConflictException("No current question"));
    }

    private QuestionResponse currentQuestionResponse(AssessmentSession session, List<Question> questions) {
        return questions.stream()
                .filter(question -> !answerRepository.existsByQuestionId(question.getId()))
                .findFirst()
                .map(question -> new QuestionResponse(
                        question.getId(),
                        question.getSequence(),
                        question.getText(),
                        question.getQuestionType(),
                        questions.size(),
                        session.getStatus() == AssessmentSessionStatus.COMPLETED
                ))
                .orElse(new QuestionResponse(null, questions.size(), null, null, questions.size(), true));
    }

    private List<Question> questions(UUID sessionId) {
        return questionRepository.findByAssessmentSessionIdOrderBySequenceAsc(sessionId);
    }

    private AssessmentSession requireSession(UUID sessionId) {
        return assessmentSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Session not found"));
    }

    public static SessionResponse toSessionResponse(AssessmentSession session) {
        return new SessionResponse(
                session.getId(),
                session.getVerificationRequest().getId(),
                session.getStatus(),
                session.getSessionMode(),
                session.getStartedAt(),
                session.getCompletedAt(),
                true,
                MOCK_NOTICE
        );
    }
}
