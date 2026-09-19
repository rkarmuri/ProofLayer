package com.prooflayer.verification.application;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.QuestionsFixture;
import com.prooflayer.api.dto.ApiDtos.CreateVerificationRequest;
import com.prooflayer.candidate.application.CandidateService;
import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.Job;
import com.prooflayer.resume.domain.Resume;
import com.prooflayer.shared.api.ConflictException;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.shared.api.UnprocessableException;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.support.Entities;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.QuestionType;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.QuestionRepository;
import com.prooflayer.verification.infrastructure.VerificationRequestRepository;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    @Mock
    private JobService jobService;
    @Mock
    private CandidateService candidateService;
    @Mock
    private SkillMapItemRepository skillMapItemRepository;
    @Mock
    private VerificationRequestRepository verificationRequestRepository;
    @Mock
    private AssessmentSessionRepository assessmentSessionRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private AiProvider aiProvider;
    @Mock
    private com.prooflayer.triage.application.TriageService triageService;
    @InjectMocks
    private VerificationService verificationService;

    @Test
    void createRejectsResumeOwnedByAnotherCandidate() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        Candidate other = Entities.candidate();
        Resume resume = Entities.resume(other);
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateService.requireCandidate(candidate.getId())).thenReturn(candidate);
        when(candidateService.requireResume(resume.getId())).thenReturn(resume);

        assertThatThrownBy(() -> verificationService.create(
                new CreateVerificationRequest(job.getId(), candidate.getId(), resume.getId())
        )).isInstanceOf(UnprocessableException.class)
                .hasMessageContaining("Resume does not belong");
    }

    @Test
    void createRejectsMissingSkillMap() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        Resume resume = Entities.resume(candidate);
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateService.requireCandidate(candidate.getId())).thenReturn(candidate);
        when(candidateService.requireResume(resume.getId())).thenReturn(resume);
        when(skillMapItemRepository.existsByJobId(job.getId())).thenReturn(false);

        assertThatThrownBy(() -> verificationService.create(
                new CreateVerificationRequest(job.getId(), candidate.getId(), resume.getId())
        )).isInstanceOf(UnprocessableException.class)
                .hasMessageContaining("Skill map must exist");
    }

    @Test
    void createStartsInCreatedWithLimitedVideoModeAndFixtureQuestions() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        Resume resume = Entities.resume(candidate);
        var javaSkill = Entities.skill(job, "Java");
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateService.requireCandidate(candidate.getId())).thenReturn(candidate);
        when(candidateService.requireResume(resume.getId())).thenReturn(resume);
        when(skillMapItemRepository.existsByJobId(job.getId())).thenReturn(true);
        when(verificationRequestRepository.save(any(VerificationRequest.class))).thenAnswer(invocation -> {
            VerificationRequest request = invocation.getArgument(0);
            setField(request, "id", UUID.randomUUID());
            return request;
        });
        when(assessmentSessionRepository.save(any(AssessmentSession.class))).thenAnswer(invocation -> {
            AssessmentSession session = invocation.getArgument(0);
            setField(session, "id", UUID.randomUUID());
            return session;
        });
        when(aiProvider.generateStructured(eq(AiOperation.GENERATE_QUESTION), any(), eq(QuestionsFixture.class)))
                .thenReturn(new QuestionsFixture(List.of(
                        new QuestionsFixture.Item(1, QuestionType.BASELINE, "Java", "What is DI?")
                )));
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(job.getId(), "Java"))
                .thenReturn(Optional.of(javaSkill));

        var response = verificationService.create(
                new CreateVerificationRequest(job.getId(), candidate.getId(), resume.getId())
        );

        ArgumentCaptor<AssessmentSession> sessionCaptor = ArgumentCaptor.forClass(AssessmentSession.class);
        verify(assessmentSessionRepository).save(sessionCaptor.capture());
        assertThat(sessionCaptor.getValue().getSessionMode()).isEqualTo(SessionMode.VIDEO_EVIDENCE_LIMITED);
        assertThat(sessionCaptor.getValue().getStatus().name()).isEqualTo("CREATED");
        assertThat(response.status()).isEqualTo(VerificationRequestStatus.CREATED);
        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
        verify(questionRepository).save(questionCaptor.capture());
        assertThat(questionCaptor.getValue().getVerificationTargetReference()).isEqualTo(javaSkill.getId());
        assertThat(questionCaptor.getValue().getSequence()).isEqualTo(1);
        verify(triageService).seedNotYetAssessed(any());
    }

    @Test
    void inviteMovesCreatedToInvited() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        var request = Entities.verification(job, candidate, Entities.resume(candidate));
        var session = Entities.session(request, com.prooflayer.verification.domain.AssessmentSessionStatus.CREATED);
        when(verificationRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(assessmentSessionRepository.findByVerificationRequestId(request.getId())).thenReturn(Optional.of(session));

        var response = verificationService.invite(request.getId());

        assertThat(request.getStatus()).isEqualTo(VerificationRequestStatus.INVITED);
        assertThat(response.status()).isEqualTo(VerificationRequestStatus.INVITED);
    }

    @Test
    void inviteRejectsInProgressVerification() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        var request = Entities.verification(job, candidate, Entities.resume(candidate));
        request.updateStatus(VerificationRequestStatus.IN_PROGRESS);
        when(verificationRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> verificationService.invite(request.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void inviteIsIdempotentWhenAlreadyInvited() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        var request = Entities.verification(job, candidate, Entities.resume(candidate));
        request.updateStatus(VerificationRequestStatus.INVITED);
        var session = Entities.session(request, com.prooflayer.verification.domain.AssessmentSessionStatus.CREATED);
        when(verificationRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(assessmentSessionRepository.findByVerificationRequestId(request.getId())).thenReturn(Optional.of(session));

        assertThat(verificationService.invite(request.getId()).status()).isEqualTo(VerificationRequestStatus.INVITED);
    }

    @Test
    void createLeavesTargetNullWhenSkillNameIsUnknown() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        Resume resume = Entities.resume(candidate);
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateService.requireCandidate(candidate.getId())).thenReturn(candidate);
        when(candidateService.requireResume(resume.getId())).thenReturn(resume);
        when(skillMapItemRepository.existsByJobId(job.getId())).thenReturn(true);
        when(verificationRequestRepository.save(any(VerificationRequest.class))).thenAnswer(invocation -> {
            VerificationRequest request = invocation.getArgument(0);
            setField(request, "id", UUID.randomUUID());
            return request;
        });
        when(assessmentSessionRepository.save(any(AssessmentSession.class))).thenAnswer(invocation -> {
            AssessmentSession session = invocation.getArgument(0);
            setField(session, "id", UUID.randomUUID());
            return session;
        });
        when(aiProvider.generateStructured(eq(AiOperation.GENERATE_QUESTION), any(), eq(QuestionsFixture.class)))
                .thenReturn(new QuestionsFixture(List.of(
                        new QuestionsFixture.Item(1, QuestionType.BASELINE, "UnknownSkill", "Tell me about it")
                )));
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(job.getId(), "UnknownSkill"))
                .thenReturn(Optional.empty());

        verificationService.create(new CreateVerificationRequest(job.getId(), candidate.getId(), resume.getId()));

        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
        verify(questionRepository).save(questionCaptor.capture());
        assertThat(questionCaptor.getValue().getVerificationTargetReference()).isNull();
    }

    @Test
    void getThrowsWhenVerificationMissing() {
        UUID id = UUID.randomUUID();
        when(verificationRequestRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> verificationService.get(id)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void getThrowsWhenSessionMissing() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        var request = Entities.verification(job, candidate, Entities.resume(candidate));
        when(verificationRequestRepository.findById(request.getId())).thenReturn(Optional.of(request));
        when(assessmentSessionRepository.findByVerificationRequestId(request.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> verificationService.get(request.getId())).isInstanceOf(NotFoundException.class);
    }
}
