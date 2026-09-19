package com.prooflayer.ai.fixtures;

import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.VerificationPriority;

import java.util.List;

public record SkillMapFixture(List<Item> items) {

    public record Item(
            String skillName,
            RequiredOrPreferred requiredOrPreferred,
            Importance importance,
            RoleLevel expectedRoleLevel,
            String competencyAreas,
            VerificationPriority verificationPriority,
            String sourceExcerpt
    ) {
    }
}
