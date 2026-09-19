package com.prooflayer.triage.application;

import com.prooflayer.api.dto.ApiDtos.TriageReasonResponse;
import com.prooflayer.api.dto.ApiDtos.TriageResponse;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.infrastructure.SkillAssessmentRepository;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.job.application.JobService;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.triage.domain.TriageAssessment;
import com.prooflayer.triage.domain.TriageReason;
import com.prooflayer.triage.domain.TriageState;
import com.prooflayer.triage.infrastructure.TriageAssessmentRepository;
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
public class TriageService {

    private final JobService jobService;
    private final VerificationRequestRepository verificationRequestRepository;
    private final AssessmentSessionRepository assessmentSessionRepository;
    private final SkillMapItemRepository skillMapItemRepository;
    private final SkillAssessmentRepository skillAssessmentRepository;
    private final EvidenceRepository evidenceRepository;
    private final TriageAssessmentRepository triageAssessmentRepository;

    public TriageService(
            JobService jobService,
            VerificationRequestRepository verificationRequestRepository,
            AssessmentSessionRepository assessmentSessionRepository,
            SkillMapItemRepository skillMapItemRepository,
            SkillAssessmentRepository skillAssessmentRepository,
            EvidenceRepository evidenceRepository,
            TriageAssessmentRepository triageAssessmentRepository
    ) {
        this.jobService = jobService;
        this.verificationRequestRepository = verificationRequestRepository;
        this.assessmentSessionRepository = assessmentSessionRepository;
        this.skillMapItemRepository = skillMapItemRepository;
        this.skillAssessmentRepository = skillAssessmentRepository;
        this.evidenceRepository = evidenceRepository;
        this.triageAssessmentRepository = triageAssessmentRepository;
    }

    @Transactional
    public void seedNotYetAssessed(VerificationRequest verification) {
        if (triageAssessmentRepository.existsByVerificationRequestId(verification.getId())) {
            return;
        }
        persist(verification, new TriageRules.Result(
                TriageState.NOT_YET_ASSESSED,
                "Verification has not produced evidence yet.",
                EvidenceConfidence.NONE,
                List.of()
        ));
    }

    @Transactional
    public void assessCompletedSession(AssessmentSession session) {
        persist(session.getVerificationRequest(), evaluate(session));
    }

    @Transactional(readOnly = true)
    public TriageResponse getTriage(UUID verificationId) {
        VerificationRequest verification = verificationRequestRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Verification not found"));
        AssessmentSession session = assessmentSessionRepository.findByVerificationRequestId(verificationId)
                .orElseThrow(() -> new NotFoundException("Session not found"));
        TriageAssessment stored = triageAssessmentRepository.findByVerificationRequestId(verificationId).orElse(null);
        if (session.getStatus() == AssessmentSessionStatus.COMPLETED && stored != null) {
            return toResponse(stored);
        }
        return toResponse(evaluate(session), verification);
    }

    @Transactional(readOnly = true)
    public List<TriageResponse> reviewQueue(UUID jobId, TriageState state) {
        jobService.require(jobId);
        return verificationRequestRepository.findByJobId(jobId).stream()
                .map(verification -> getTriage(verification.getId()))
                .filter(item -> state == null || item.state() == state)
                .toList();
    }

    private TriageRules.Result evaluate(AssessmentSession session) {
        VerificationRequest verification = session.getVerificationRequest();
        return TriageRules.evaluate(
                session.getStatus(),
                skillMapItemRepository.findByJobIdOrderBySkillNameAsc(verification.getJob().getId()),
                skillAssessmentRepository.findByVerificationRequestId(verification.getId()),
                evidenceRepository.findByAssessmentSessionId(session.getId())
        );
    }

    private void persist(VerificationRequest verification, TriageRules.Result result) {
        TriageAssessment assessment = triageAssessmentRepository.findByVerificationRequestId(verification.getId())
                .orElseGet(() -> new TriageAssessment(
                        verification,
                        result.state(),
                        result.attentionSummary(),
                        result.confidence()
                ));
        List<TriageReason> reasons = result.reasons().stream()
                .map(draft -> new TriageReason(
                        assessment,
                        draft.skillMapItemId(),
                        draft.skillName(),
                        draft.code(),
                        draft.text(),
                        draft.severity(),
                        draft.evidenceIds(),
                        draft.answerIds()
                ))
                .toList();
        assessment.replace(result.state(), result.attentionSummary(), result.confidence(), reasons);
        triageAssessmentRepository.save(assessment);
    }

    private static TriageResponse toResponse(TriageAssessment assessment) {
        return new TriageResponse(
                assessment.getVerificationRequest().getId(),
                assessment.getVerificationRequest().getCandidate().getName(),
                assessment.getVerificationRequest().getCandidate().getId(),
                assessment.getState(),
                assessment.getAttentionSummary(),
                assessment.getConfidence(),
                assessment.getTriageVersion(),
                assessment.getReasons().stream().map(TriageService::toReason).toList()
        );
    }

    private static TriageResponse toResponse(TriageRules.Result result, VerificationRequest verification) {
        return new TriageResponse(
                verification.getId(),
                verification.getCandidate().getName(),
                verification.getCandidate().getId(),
                result.state(),
                result.attentionSummary(),
                result.confidence(),
                TriageAssessment.VERSION,
                result.reasons().stream()
                        .map(draft -> new TriageReasonResponse(
                                draft.code(),
                                draft.text(),
                                draft.skillName(),
                                draft.severity(),
                                List.copyOf(draft.evidenceIds()),
                                List.copyOf(draft.answerIds())
                        ))
                        .toList()
        );
    }

    private static TriageReasonResponse toReason(TriageReason reason) {
        return new TriageReasonResponse(
                reason.getReasonCode(),
                reason.getReasonText(),
                reason.getSkillName(),
                reason.getSeverity(),
                List.copyOf(reason.getSupportingEvidenceIds()),
                List.copyOf(reason.getSupportingAnswerIds())
        );
    }
}
