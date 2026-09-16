package com.prooflayer.job.domain;

import com.prooflayer.shared.domain.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "jobs")
public class Job extends AuditedEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_level", nullable = false)
    private RoleLevel roleLevel;

    protected Job() {
    }

    public Job(String title, String description, RoleLevel roleLevel) {
        this.title = title;
        this.description = description;
        this.roleLevel = roleLevel;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public RoleLevel getRoleLevel() {
        return roleLevel;
    }
}
