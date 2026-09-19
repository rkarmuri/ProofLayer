package com.prooflayer.verification.application;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.QuestionsFixture;
import com.prooflayer.api.dto.ApiDtos.CreateVerificationRequest;
import com.prooflayer.api.dto.ApiDtos.VerificationResponse;
import com.prooflayer.candidate.application.CandidateService;
import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.Job;
import com.prooflayer.resume.domain.Resume;
import com.prooflayer.shared.api.ConflictException;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.shared.api.UnprocessableException;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.triage.application.TriageService;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.QuestionRepository;
import com.prooflayer.verification.infrastructure.VerificationRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class VerificationService {

    private final JobService jobService;
    private final CandidateService candidateService;
    private final SkillMapItemRepository skillMapItemRepository;
    private final VerificationRequestRepository verificationRequestRepository;
    private final AssessmentSessionRepository assessmentSessionRepository;
    private final QuestionRepository questionRepository;
    private final AiProvider aiProvider;
    private final TriageService triageService;

    public VerificationService(
            JobService jobService,
            CandidateService candidateService,
            SkillMapItemRepository skillMapItemRepository,
            VerificationRequestRepository verificationRequestRepository,
            AssessmentSessionRepository assessmentSessionRepository,
            QuestionRepository questionRepository,
            AiProvider aiProvider,
            TriageService triageService
    ) {
        this.jobService = jobService;
        this.candidateService = candidateService;
        this.skillMapItemRepository = skillMapItemRepository;
        this.verificationRequestRepository = verificationRequestRepository;
        this.assessmentSessionRepository = assessmentSessionRepository;
        this.questionRepository = questionRepository;
        this.aiProvider = aiProvider;
        this.triageService = triageService;
    }

    @Transactional
    public VerificationResponse create(CreateVerificationRequest request) {
        Job job = jobService.require(request.jobId());
        Candidate candidate = candidateService.requireCandidate(request.candidateId());
        Resume resume = candidateService.requireResume(request.resumeId());
        if (!resume.getCandidate().getId().equals(candidate.getId())) {
            throw new UnprocessableException("Resume does not belong to candidate");
        }
        if (!skillMapItemRepository.existsByJobId(job.getId())) {
            throw new UnprocessableException("Skill map must exist before creating a verification");
        }

        VerificationRequest verification = verificationRequestRepository.save(
                new VerificationRequest(job, candidate, resume, VerificationRequestStatus.CREATED)
        );
        AssessmentSession session = assessmentSessionRepository.save(new AssessmentSession(
                verification,
                AssessmentSessionStatus.CREATED,
                SessionMode.VIDEO_EVIDENCE_LIMITED
        ));
        QuestionsFixture questions = aiProvider.generateStructured(
                AiOperation.GENERATE_QUESTION,
                verification,
                QuestionsFixture.class
        );
        for (QuestionsFixture.Item item : questions.questions()) {
            UUID targetId = skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(job.getId(), item.skillName())
                    .map(skill -> skill.getId())
                    .orElse(null);
            questionRepository.save(new Question(session, item.sequence(), item.text(), item.questionType(), targetId));
        }
        triageService.seedNotYetAssessed(verification);
        return toResponse(verification, session);
    }

    @Transactional
    public VerificationResponse invite(UUID verificationId) {
        VerificationRequest verification = require(verificationId);
        if (verification.getStatus() != VerificationRequestStatus.CREATED
                && verification.getStatus() != VerificationRequestStatus.INVITED) {
            throw new ConflictException("Verification cannot be invited in status " + verification.getStatus());
        }
        verification.updateStatus(VerificationRequestStatus.INVITED);
        AssessmentSession session = sessionFor(verificationId);
        return toResponse(verification, session);
    }

    @Transactional(readOnly = true)
    public VerificationResponse get(UUID verificationId) {
        return toResponse(require(verificationId), sessionFor(verificationId));
    }

    public VerificationRequest require(UUID verificationId) {
        return verificationRequestRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Verification not found"));
    }

    public AssessmentSession sessionFor(UUID verificationId) {
        return assessmentSessionRepository.findByVerificationRequestId(verificationId)
                .orElseThrow(() -> new NotFoundException("Session not found"));
    }

    private static VerificationResponse toResponse(VerificationRequest verification, AssessmentSession session) {
        return new VerificationResponse(
                verification.getId(),
                verification.getJob().getId(),
                verification.getCandidate().getId(),
                verification.getResume().getId(),
                session.getId(),
                verification.getStatus()
        );
    }
}
