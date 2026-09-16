package com.prooflayer.verification.domain;

import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.job.domain.Job;
import com.prooflayer.resume.domain.Resume;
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
@Table(name = "verification_requests")
public class VerificationRequest extends AuditedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationRequestStatus status;

    protected VerificationRequest() {
    }

    public VerificationRequest(Job job, Candidate candidate, Resume resume, VerificationRequestStatus status) {
        this.job = job;
        this.candidate = candidate;
        this.resume = resume;
        this.status = status;
    }

    public Job getJob() {
        return job;
    }

    public Candidate getCandidate() {
        return candidate;
    }

    public Resume getResume() {
        return resume;
    }

    public VerificationRequestStatus getStatus() {
        return status;
    }

    public void updateStatus(VerificationRequestStatus status) {
        this.status = status;
    }
}
