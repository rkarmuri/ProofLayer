package com.prooflayer.skillmap.domain;

import com.prooflayer.job.domain.Job;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.shared.domain.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "skill_map_items")
public class SkillMapItem extends AuditedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "skill_name", nullable = false)
    private String skillName;

    @Enumerated(EnumType.STRING)
    @Column(name = "required_or_preferred", nullable = false)
    private RequiredOrPreferred requiredOrPreferred;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Importance importance;

    @Enumerated(EnumType.STRING)
    @Column(name = "expected_role_level", nullable = false)
    private RoleLevel expectedRoleLevel;

    @Column(name = "competency_areas")
    private String competencyAreas;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_priority", nullable = false)
    private VerificationPriority verificationPriority;

    @Column(name = "source_excerpt")
    private String sourceExcerpt;

    protected SkillMapItem() {
    }

    public SkillMapItem(
            Job job,
            String skillName,
            RequiredOrPreferred requiredOrPreferred,
            Importance importance,
            RoleLevel expectedRoleLevel,
            String competencyAreas,
            VerificationPriority verificationPriority,
            String sourceExcerpt
    ) {
        this.job = job;
        this.skillName = skillName;
        this.requiredOrPreferred = requiredOrPreferred;
        this.importance = importance;
        this.expectedRoleLevel = expectedRoleLevel;
        this.competencyAreas = competencyAreas;
        this.verificationPriority = verificationPriority;
        this.sourceExcerpt = sourceExcerpt;
    }

    public Job getJob() {
        return job;
    }

    public String getSkillName() {
        return skillName;
    }

    public RequiredOrPreferred getRequiredOrPreferred() {
        return requiredOrPreferred;
    }

    public Importance getImportance() {
        return importance;
    }

    public RoleLevel getExpectedRoleLevel() {
        return expectedRoleLevel;
    }

    public String getCompetencyAreas() {
        return competencyAreas;
    }

    public VerificationPriority getVerificationPriority() {
        return verificationPriority;
    }

    public String getSourceExcerpt() {
        return sourceExcerpt;
    }

    public void update(
            RequiredOrPreferred requiredOrPreferred,
            Importance importance,
            RoleLevel expectedRoleLevel,
            String competencyAreas,
            VerificationPriority verificationPriority,
            String sourceExcerpt
    ) {
        this.requiredOrPreferred = requiredOrPreferred;
        this.importance = importance;
        this.expectedRoleLevel = expectedRoleLevel;
        this.competencyAreas = competencyAreas;
        this.verificationPriority = verificationPriority;
        this.sourceExcerpt = sourceExcerpt;
    }
}
