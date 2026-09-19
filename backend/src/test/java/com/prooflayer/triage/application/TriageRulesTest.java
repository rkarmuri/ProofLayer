package com.prooflayer.triage.application;

import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.domain.EvidenceStrength;
import com.prooflayer.evidence.domain.EvidenceType;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.domain.VerificationPriority;
import com.prooflayer.support.Entities;
import com.prooflayer.triage.domain.TriageReasonCode;
import com.prooflayer.triage.domain.TriageState;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TriageRulesTest {

    @Test
    void createdAndConsentedAreNotYetAssessed() {
        var job = Entities.job();
        var skills = List.of(Entities.skill(job, "Java"));
        assertThat(TriageRules.evaluate(AssessmentSessionStatus.CREATED, skills, List.of(), List.of()).state())
                .isEqualTo(TriageState.NOT_YET_ASSESSED);
        assertThat(TriageRules.evaluate(AssessmentSessionStatus.CONSENTED, skills, List.of(), List.of()).state())
                .isEqualTo(TriageState.NOT_YET_ASSESSED);
        assertThat(TriageRules.evaluate(AssessmentSessionStatus.CREATED, skills, List.of(), List.of()).reasons()).isEmpty();
    }

    @Test
    void startedIncompleteSessionsAreIncompleteNotFailed() {
        var job = Entities.job();
        var skills = List.of(Entities.skill(job, "Java"));
        var result = TriageRules.evaluate(AssessmentSessionStatus.IN_PROGRESS, skills, List.of(), List.of());
        assertThat(result.state()).isEqualTo(TriageState.INCOMPLETE);
        assertThat(result.reasons()).extracting(TriageRules.ReasonDraft::code)
                .containsExactly(TriageReasonCode.INCOMPLETE_ASSESSMENT);
        assertThat(result.attentionSummary()).doesNotContainIgnoringCase("reject");
        assertThat(result.attentionSummary()).doesNotContainIgnoringCase("hire");
    }

    @Test
    void importantSkillNotAssessedIsInsufficientEvidenceAndNotFailed() {
        var job = Entities.job();
        var java = Entities.skill(job, "Java");
        var verification = Entities.verification(job, Entities.candidate(), Entities.resume(Entities.candidate()));
        var assessment = Entities.assessment(
                verification,
                java,
                DemonstratedLevel.NOT_ASSESSED,
                EvidenceConfidence.NONE,
                SkillAssessmentStatus.NOT_ASSESSED
        );
        var result = TriageRules.evaluate(
                AssessmentSessionStatus.COMPLETED,
                List.of(java),
                List.of(assessment),
                List.of()
        );
        assertThat(result.state()).isEqualTo(TriageState.INSUFFICIENT_EVIDENCE);
        assertThat(result.reasons()).extracting(TriageRules.ReasonDraft::code)
                .contains(TriageReasonCode.LOW_EVIDENCE_COVERAGE);
        assertThat(result.reasons().getFirst().text()).contains("Not assessed is not a failed skill");
    }

    @Test
    void unresolvedImportantSkillNeedsReviewWithEvidenceIds() {
        var job = Entities.job();
        var java = Entities.skill(job, "Java");
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        var session = Entities.session(verification, AssessmentSessionStatus.COMPLETED);
        var question = Entities.question(session, 1, "Java");
        var answer = Entities.answer(session, question, "partial");
        Evidence evidence = Entities.evidence(session, question, answer, "Java");
        SkillAssessment assessment = Entities.assessment(
                verification,
                java,
                DemonstratedLevel.PARTIALLY_DEMONSTRATED,
                EvidenceConfidence.MEDIUM,
                SkillAssessmentStatus.PARTIALLY_VERIFIED
        );
        var result = TriageRules.evaluate(
                AssessmentSessionStatus.COMPLETED,
                List.of(java),
                List.of(assessment),
                List.of(evidence)
        );
        assertThat(result.state()).isEqualTo(TriageState.NEEDS_REVIEW);
        assertThat(result.reasons()).isNotEmpty();
        assertThat(result.reasons()).anySatisfy(reason -> {
            assertThat(reason.code()).isEqualTo(TriageReasonCode.CRITICAL_SKILL_UNRESOLVED);
            assertThat(reason.evidenceIds()).containsExactly(evidence.getId());
            assertThat(reason.answerIds()).containsExactly(answer.getId());
        });
        assertThat(result.attentionSummary()).doesNotContainIgnoringCase("hire");
        assertThat(result.attentionSummary()).doesNotContainIgnoringCase("reject");
    }

    @Test
    void verifiedImportantSkillsAreReadyForInterviewReviewNotAutoHire() {
        var job = Entities.job();
        var java = Entities.skill(job, "Java");
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        SkillAssessment assessment = Entities.assessment(
                verification,
                java,
                DemonstratedLevel.DEMONSTRATED,
                EvidenceConfidence.HIGH,
                SkillAssessmentStatus.VERIFIED
        );
        var result = TriageRules.evaluate(
                AssessmentSessionStatus.COMPLETED,
                List.of(java),
                List.of(assessment),
                List.of()
        );
        assertThat(result.state()).isEqualTo(TriageState.READY_FOR_INTERVIEW_REVIEW);
        assertThat(result.reasons()).isEmpty();
        assertThat(result.attentionSummary()).contains("not a hiring recommendation");
    }

    @Test
    void preferredLowPrioritySkillsDoNotDriveInsufficientEvidence() {
        var job = Entities.job();
        var preferred = Entities.withId(new SkillMapItem(
                job,
                "Nice to have",
                RequiredOrPreferred.PREFERRED,
                Importance.LOW,
                RoleLevel.MID_LEVEL,
                "optional",
                VerificationPriority.LOW,
                "excerpt"
        ), UUID.randomUUID());
        var result = TriageRules.evaluate(
                AssessmentSessionStatus.COMPLETED,
                List.of(preferred),
                List.of(),
                List.of()
        );
        assertThat(result.state()).isEqualTo(TriageState.READY_FOR_INTERVIEW_REVIEW);
    }

    @Test
    void skippedEvidenceIsInsufficientNotFailed() {
        var job = Entities.job();
        var java = Entities.skill(job, "Java");
        var candidate = Entities.candidate();
        var verification = Entities.verification(job, candidate, Entities.resume(candidate));
        var session = Entities.session(verification, AssessmentSessionStatus.COMPLETED);
        var question = Entities.question(session, 1, "Java");
        var answer = Entities.answer(session, question, "");
        Evidence skipped = Entities.withId(new Evidence(
                session,
                question,
                answer,
                "Java",
                EvidenceType.NO_EVIDENCE,
                EvidenceStrength.NONE,
                "Skipped"
        ), UUID.randomUUID());
        SkillAssessment assessment = Entities.assessment(
                verification,
                java,
                DemonstratedLevel.NOT_ASSESSED,
                EvidenceConfidence.NONE,
                SkillAssessmentStatus.NOT_ASSESSED
        );
        var result = TriageRules.evaluate(
                AssessmentSessionStatus.COMPLETED,
                List.of(java),
                List.of(assessment),
                List.of(skipped)
        );
        assertThat(result.state()).isEqualTo(TriageState.INSUFFICIENT_EVIDENCE);
        assertThat(result.reasons()).extracting(TriageRules.ReasonDraft::code)
                .contains(TriageReasonCode.LOW_EVIDENCE_COVERAGE);
        assertThat(result.reasons().getFirst().text()).contains("Not assessed is not a failed skill");
    }
}
