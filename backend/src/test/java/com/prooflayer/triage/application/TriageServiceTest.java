package com.prooflayer.triage.application;

import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evaluation.infrastructure.SkillAssessmentRepository;
import com.prooflayer.evidence.infrastructure.EvidenceRepository;
import com.prooflayer.job.application.JobService;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.support.Entities;
import com.prooflayer.triage.domain.TriageAssessment;
import com.prooflayer.triage.domain.TriageState;
import com.prooflayer.triage.infrastructure.TriageAssessmentRepository;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.VerificationRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TriageServiceTest {

    @Mock
    private JobService jobService;
    @Mock
    private VerificationRequestRepository verificationRequestRepository;
    @Mock
    private AssessmentSessionRepository assessmentSessionRepository;
    @Mock
    private SkillMapItemRepository skillMapItemRepository;
    @Mock
    private SkillAssessmentRepository skillAssessmentRepository;
    @Mock
    private EvidenceRepository evidenceRepository;
    @Mock
    private TriageAssessmentRepository triageAssessmentRepository;
    @InjectMocks
    private TriageService triageService;

    @Test
    void seedSkipsWhenTriageAlreadyExists() {
        var job = Entities.job();
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        when(triageAssessmentRepository.existsByVerificationRequestId(verification.getId())).thenReturn(true);

        triageService.seedNotYetAssessed(verification);

        verify(triageAssessmentRepository, never()).save(any());
    }

    @Test
    void completedSessionPersistsNeedsReviewWithoutHireOrReject() {
        var job = Entities.job();
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        var session = Entities.session(verification, AssessmentSessionStatus.COMPLETED);
        var java = Entities.skill(job, "Java");
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of(java));
        when(skillAssessmentRepository.findByVerificationRequestId(verification.getId())).thenReturn(List.of(
                Entities.assessment(
                        verification,
                        java,
                        DemonstratedLevel.PARTIALLY_DEMONSTRATED,
                        EvidenceConfidence.MEDIUM,
                        SkillAssessmentStatus.PARTIALLY_VERIFIED
                )
        ));
        when(evidenceRepository.findByAssessmentSessionId(session.getId())).thenReturn(List.of());
        when(triageAssessmentRepository.findByVerificationRequestId(verification.getId())).thenReturn(Optional.empty());
        when(triageAssessmentRepository.save(any(TriageAssessment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        triageService.assessCompletedSession(session);

        ArgumentCaptor<TriageAssessment> captor = ArgumentCaptor.forClass(TriageAssessment.class);
        verify(triageAssessmentRepository).save(captor.capture());
        assertThat(captor.getValue().getState()).isEqualTo(TriageState.NEEDS_REVIEW);
        assertThat(captor.getValue().getReasons()).isNotEmpty();
        assertThat(captor.getValue().getAttentionSummary()).doesNotContainIgnoringCase("hire");
        assertThat(captor.getValue().getAttentionSummary()).doesNotContainIgnoringCase("reject");
    }

    @Test
    void liveIncompleteOverridesStoredNotYetAssessed() {
        var job = Entities.job();
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        var session = Entities.session(verification, AssessmentSessionStatus.IN_PROGRESS);
        when(verificationRequestRepository.findById(verification.getId())).thenReturn(Optional.of(verification));
        when(assessmentSessionRepository.findByVerificationRequestId(verification.getId())).thenReturn(Optional.of(session));
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of(Entities.skill(job, "Java")));
        when(skillAssessmentRepository.findByVerificationRequestId(verification.getId())).thenReturn(List.of());
        when(evidenceRepository.findByAssessmentSessionId(session.getId())).thenReturn(List.of());

        var response = triageService.getTriage(verification.getId());

        assertThat(response.state()).isEqualTo(TriageState.INCOMPLETE);
    }

    @Test
    void reviewQueueFiltersByState() {
        var job = Entities.job();
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        var session = Entities.session(verification, AssessmentSessionStatus.CREATED);
        when(jobService.require(job.getId())).thenReturn(job);
        when(verificationRequestRepository.findByJobId(job.getId())).thenReturn(List.of(verification));
        when(verificationRequestRepository.findById(verification.getId())).thenReturn(Optional.of(verification));
        when(assessmentSessionRepository.findByVerificationRequestId(verification.getId())).thenReturn(Optional.of(session));
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of());
        when(skillAssessmentRepository.findByVerificationRequestId(verification.getId())).thenReturn(List.of());
        when(evidenceRepository.findByAssessmentSessionId(session.getId())).thenReturn(List.of());

        assertThat(triageService.reviewQueue(job.getId(), TriageState.NOT_YET_ASSESSED)).hasSize(1);
        assertThat(triageService.reviewQueue(job.getId(), TriageState.NEEDS_REVIEW)).isEmpty();
    }
}
