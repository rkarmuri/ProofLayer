package com.prooflayer.ai;

import com.prooflayer.ai.fixtures.SkillMapFixture;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.VerificationPriority;

import java.util.List;
import java.util.Locale;

public final class JobAnalysisMapper {

    private JobAnalysisMapper() {
    }

    public static SkillMapFixture toSkillMapFixture(JobAnalysisOutput output, String jobDescription) {
        if (output == null || output.requirements() == null || output.requirements().isEmpty()) {
            throw new AiException(AiException.RESPONSE_INVALID, "Job analysis returned no requirements");
        }
        List<SkillMapFixture.Item> items = output.requirements().stream()
                .map(requirement -> toItem(requirement, jobDescription))
                .toList();
        return new SkillMapFixture(items);
    }

    static SkillMapFixture.Item toItem(JobAnalysisOutput.Requirement requirement, String jobDescription) {
        if (requirement.skill() == null || requirement.skill().isBlank()) {
            throw new AiException(AiException.RESPONSE_INVALID, "Job analysis requirement is missing skill");
        }
        Importance importance = parseEnum(Importance.class, requirement.importance(), "importance");
        RoleLevel expectedLevel = parseEnum(RoleLevel.class, requirement.expectedLevel(), "expectedLevel");
        String excerpt = sanitizeExcerpt(requirement.sourceExcerpt(), jobDescription);
        String competencyAreas = requirement.competencyAreas() == null
                ? null
                : String.join(", ", requirement.competencyAreas().stream().filter(area -> area != null && !area.isBlank()).toList());
        return new SkillMapFixture.Item(
                requirement.skill().trim(),
                requirement.required() ? RequiredOrPreferred.REQUIRED : RequiredOrPreferred.PREFERRED,
                importance,
                expectedLevel,
                competencyAreas == null || competencyAreas.isBlank() ? null : competencyAreas,
                verificationPriority(requirement.required(), importance),
                excerpt
        );
    }

    static String sanitizeExcerpt(String excerpt, String jobDescription) {
        if (excerpt == null || excerpt.isBlank()) {
            return null;
        }
        String trimmed = excerpt.trim();
        if (jobDescription == null || jobDescription.isBlank()) {
            return null;
        }
        if (jobDescription.toLowerCase(Locale.ROOT).contains(trimmed.toLowerCase(Locale.ROOT))) {
            return trimmed;
        }
        return null;
    }

    private static VerificationPriority verificationPriority(boolean required, Importance importance) {
        if (required || importance == Importance.HIGH) {
            return VerificationPriority.HIGH;
        }
        if (importance == Importance.LOW) {
            return VerificationPriority.LOW;
        }
        return VerificationPriority.MEDIUM;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String field) {
        if (value == null || value.isBlank()) {
            throw new AiException(AiException.RESPONSE_INVALID, "Job analysis requirement is missing " + field);
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new AiException(AiException.RESPONSE_INVALID, "Job analysis returned an invalid " + field);
        }
    }
}
