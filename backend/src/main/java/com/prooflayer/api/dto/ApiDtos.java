package com.prooflayer.api.dto;

import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evidence.domain.EvidenceStrength;
import com.prooflayer.evidence.domain.EvidenceType;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.recruiter.domain.RecruiterDecisionType;
import com.prooflayer.reporting.domain.OverallEvidence;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.VerificationPriority;
import com.prooflayer.triage.domain.TriageReasonCode;
import com.prooflayer.triage.domain.TriageSeverity;
import com.prooflayer.triage.domain.TriageState;
import com.prooflayer.verification.domain.QuestionType;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ApiDtos {

    private ApiDtos() {
    }

    public record CreateJobRequest(
            @NotBlank String title,
            @NotBlank String description,
            @NotNull RoleLevel roleLevel
    ) {
    }

    public record JobResponse(UUID id, String title, String description, RoleLevel roleLevel) {
    }

    public record SkillMapItemResponse(
            UUID id,
            String skillName,
            RequiredOrPreferred requiredOrPreferred,
            Importance importance,
            RoleLevel expectedRoleLevel,
            String competencyAreas,
            VerificationPriority verificationPriority,
            String sourceExcerpt
    ) {
    }

    public record SkillMapResponse(UUID jobId, List<SkillMapItemResponse> items) {
    }

    public record SkillMapPatchRequest(List<SkillMapItemPatch> items) {
    }

    public record SkillMapItemPatch(
            UUID id,
            String skillName,
            RequiredOrPreferred requiredOrPreferred,
            Importance importance,
            RoleLevel expectedRoleLevel,
            String competencyAreas,
            VerificationPriority verificationPriority,
            String sourceExcerpt
    ) {
    }

    public record CreateCandidateRequest(@NotBlank String name, @NotBlank String email) {
    }

    public record CandidateResponse(UUID id, UUID jobId, String name, String email) {
    }

    public record ResumeResponse(
            UUID id,
            UUID candidateId,
            String originalFilename,
            String contentType,
            String storageReference,
            String extractedText
    ) {
    }

    public record CreateVerificationRequest(
            @NotNull UUID jobId,
            @NotNull UUID candidateId,
            @NotNull UUID resumeId
    ) {
    }

    public record VerificationResponse(
            UUID id,
            UUID jobId,
            UUID candidateId,
            UUID resumeId,
            UUID sessionId,
            VerificationRequestStatus status
    ) {
    }

    public record SessionResponse(
            UUID id,
            UUID verificationRequestId,
            AssessmentSessionStatus status,
            SessionMode sessionMode,
            Instant startedAt,
            Instant completedAt,
            boolean mockSession,
            String mockNotice
    ) {
    }

    public record QuestionResponse(
            UUID id,
            int sequence,
            String text,
            QuestionType questionType,
            int totalQuestions,
            boolean sessionComplete
    ) {
    }

    public record SubmitAnswerRequest(@NotBlank String answerText, Integer durationSeconds) {
    }

    public record AnswerResponse(UUID id, UUID questionId, String answerText, Instant submittedAt) {
    }

    public record FeedbackResponse(List<String> glows, List<String> grows) {
    }

    public record EvidenceResponse(
            UUID id,
            UUID questionId,
            UUID answerId,
            String skillName,
            EvidenceType evidenceType,
            EvidenceStrength evidenceStrength,
            String evidenceText,
            String questionText,
            String answerText
    ) {
    }

    public record SkillMatrixRow(
            String skillName,
            String resumeClaim,
            DemonstratedLevel demonstratedLevel,
            EvidenceConfidence confidence,
            SkillAssessmentStatus status,
            List<UUID> evidenceIds
    ) {
    }

    public record RecruiterReportResponse(
            UUID verificationId,
            String candidateName,
            String roleTitle,
            OverallEvidence overallEvidence,
            SessionMode sessionMode,
            List<String> strengths,
            List<String> gaps,
            List<SkillMatrixRow> skillMatrix,
            List<String> interviewFocus,
            List<EvidenceResponse> evidence,
            RecruiterDecisionType decision,
            String decisionNotes
    ) {
    }

    public record RecruiterDecisionRequest(@NotNull RecruiterDecisionType decision, String notes) {
    }

    public record TriageReasonResponse(
            TriageReasonCode reasonCode,
            String reasonText,
            String skillName,
            TriageSeverity severity,
            List<UUID> evidenceIds,
            List<UUID> answerIds
    ) {
    }

    public record TriageResponse(
            UUID verificationId,
            String candidateName,
            UUID candidateId,
            TriageState state,
            String attentionSummary,
            EvidenceConfidence confidence,
            String triageVersion,
            List<TriageReasonResponse> reasons
    ) {
    }
}
