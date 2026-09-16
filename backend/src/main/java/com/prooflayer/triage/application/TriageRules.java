package com.prooflayer.triage.application;

import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.domain.EvidenceType;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.domain.VerificationPriority;
import com.prooflayer.triage.domain.TriageReasonCode;
import com.prooflayer.triage.domain.TriageSeverity;
import com.prooflayer.triage.domain.TriageState;
import com.prooflayer.verification.domain.AssessmentSessionStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class TriageRules {

    private TriageRules() {
    }

    public record ReasonDraft(
            UUID skillMapItemId,
            String skillName,
            TriageReasonCode code,
            String text,
            TriageSeverity severity,
            List<UUID> evidenceIds,
            List<UUID> answerIds
    ) {
    }

    public record Result(
            TriageState state,
            String attentionSummary,
            EvidenceConfidence confidence,
            List<ReasonDraft> reasons
    ) {
    }

    public static Result evaluate(
            AssessmentSessionStatus sessionStatus,
            List<SkillMapItem> skills,
            List<SkillAssessment> assessments,
            List<Evidence> evidence
    ) {
        if (sessionStatus == AssessmentSessionStatus.CREATED || sessionStatus == AssessmentSessionStatus.CONSENTED) {
            return new Result(
                    TriageState.NOT_YET_ASSESSED,
                    "Verification has not produced evidence yet.",
                    EvidenceConfidence.NONE,
                    List.of()
            );
        }
        if (sessionStatus != AssessmentSessionStatus.COMPLETED) {
            return new Result(
                    TriageState.INCOMPLETE,
                    "The candidate started verification but has not completed it.",
                    EvidenceConfidence.NONE,
                    List.of(new ReasonDraft(
                            null,
                            null,
                            TriageReasonCode.INCOMPLETE_ASSESSMENT,
                            "Session status is " + sessionStatus + ". Incomplete sessions are not treated as failed skills.",
                            TriageSeverity.MEDIUM,
                            List.of(),
                            List.of()
                    ))
            );
        }

        Map<UUID, SkillAssessment> bySkillId = assessments.stream()
                .collect(Collectors.toMap(item -> item.getSkillMapItem().getId(), Function.identity(), (a, b) -> a));
        List<ReasonDraft> reasons = new ArrayList<>();
        int important = 0;
        int verifiedImportant = 0;
        int unassessedImportant = 0;

        for (SkillMapItem skill : skills) {
            boolean importantSkill = isImportant(skill);
            if (!importantSkill) {
                continue;
            }
            important++;
            SkillAssessment assessment = bySkillId.get(skill.getId());
            List<Evidence> skillEvidence = evidence.stream()
                    .filter(item -> skill.getSkillName().equalsIgnoreCase(item.getSkillName()))
                    .toList();
            List<UUID> evidenceIds = skillEvidence.stream().map(Evidence::getId).toList();
            List<UUID> answerIds = skillEvidence.stream().map(item -> item.getAnswer().getId()).distinct().toList();

            if (assessment == null || assessment.getStatus() == SkillAssessmentStatus.NOT_ASSESSED
                    || assessment.getDemonstratedLevel() == DemonstratedLevel.NOT_ASSESSED) {
                unassessedImportant++;
                reasons.add(new ReasonDraft(
                        skill.getId(),
                        skill.getSkillName(),
                        TriageReasonCode.LOW_EVIDENCE_COVERAGE,
                        skill.getSkillName() + " was not assessed. Not assessed is not a failed skill.",
                        TriageSeverity.HIGH,
                        evidenceIds,
                        answerIds
                ));
                continue;
            }

            boolean skippedOnly = !skillEvidence.isEmpty() && skillEvidence.stream()
                    .allMatch(item -> item.getEvidenceType() == EvidenceType.NO_EVIDENCE);
            if (skippedOnly || assessment.getStatus() == SkillAssessmentStatus.INSUFFICIENT_EVIDENCE) {
                unassessedImportant++;
                reasons.add(new ReasonDraft(
                        skill.getId(),
                        skill.getSkillName(),
                        TriageReasonCode.INCOMPLETE_ASSESSMENT,
                        skill.getSkillName() + " does not have enough evidence to evaluate. Insufficient evidence is not an automatic reject.",
                        TriageSeverity.HIGH,
                        evidenceIds,
                        answerIds
                ));
            }

            if (assessment.getStatus() == SkillAssessmentStatus.PARTIALLY_VERIFIED
                    || assessment.getDemonstratedLevel() == DemonstratedLevel.PARTIALLY_DEMONSTRATED
                    || assessment.getDemonstratedLevel() == DemonstratedLevel.LIMITED_EVIDENCE) {
                reasons.add(new ReasonDraft(
                        skill.getId(),
                        skill.getSkillName(),
                        TriageReasonCode.CRITICAL_SKILL_UNRESOLVED,
                        skill.getSkillName() + " is important for the role and remains unresolved.",
                        TriageSeverity.HIGH,
                        evidenceIds,
                        answerIds
                ));
            }

            if (assessment.getStatus() == SkillAssessmentStatus.VERIFIED) {
                verifiedImportant++;
            }

            if (assessment.getResumeClaim() != null && !assessment.getResumeClaim().isBlank()
                    && (assessment.getDemonstratedLevel() == DemonstratedLevel.LIMITED_EVIDENCE
                    || assessment.getDemonstratedLevel() == DemonstratedLevel.PARTIALLY_DEMONSTRATED)
                    && assessment.getStatus() != SkillAssessmentStatus.VERIFIED) {
                reasons.add(new ReasonDraft(
                        skill.getId(),
                        skill.getSkillName(),
                        TriageReasonCode.CLAIM_EVIDENCE_MISMATCH,
                        "Resume claim for " + skill.getSkillName() + " is stronger than demonstrated evidence.",
                        TriageSeverity.MEDIUM,
                        evidenceIds,
                        answerIds
                ));
            }

            if (assessment.getConfidence() == EvidenceConfidence.LOW
                    && assessment.getStatus() != SkillAssessmentStatus.NOT_ASSESSED) {
                reasons.add(new ReasonDraft(
                        skill.getId(),
                        skill.getSkillName(),
                        TriageReasonCode.INSUFFICIENT_CONFIDENCE,
                        "Evidence confidence for " + skill.getSkillName() + " is low and needs recruiter context.",
                        TriageSeverity.MEDIUM,
                        evidenceIds,
                        answerIds
                ));
            }
        }

        List<ReasonDraft> unique = dedupe(reasons);
        if (important > 0 && unassessedImportant == important) {
            return new Result(
                    TriageState.INSUFFICIENT_EVIDENCE,
                    "Important requirements were not adequately verified. This is not an automatic hiring reject.",
                    EvidenceConfidence.LOW,
                    unique
            );
        }
        if (!unique.isEmpty()) {
            return new Result(
                    TriageState.NEEDS_REVIEW,
                    "Unresolved evidence requires recruiter attention.",
                    EvidenceConfidence.MEDIUM,
                    unique
            );
        }
        if (important == 0 || verifiedImportant == important) {
            return new Result(
                    TriageState.READY_FOR_INTERVIEW_REVIEW,
                    "Important requirements have meaningful evidence coverage. This is not a hiring recommendation.",
                    EvidenceConfidence.HIGH,
                    List.of()
            );
        }
        return new Result(
                TriageState.NEEDS_REVIEW,
                "The completed session still needs recruiter attention.",
                EvidenceConfidence.MEDIUM,
                unique
        );
    }

    static boolean isImportant(SkillMapItem skill) {
        return skill.getRequiredOrPreferred() == RequiredOrPreferred.REQUIRED
                || skill.getVerificationPriority() == VerificationPriority.HIGH;
    }

    private static List<ReasonDraft> dedupe(List<ReasonDraft> reasons) {
        return reasons.stream()
                .collect(Collectors.toMap(
                        item -> item.skillName() + ":" + item.code(),
                        Function.identity(),
                        (a, b) -> a
                ))
                .values()
                .stream()
                .toList();
    }
}
