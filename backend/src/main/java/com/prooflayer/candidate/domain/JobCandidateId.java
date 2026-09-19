package com.prooflayer.candidate.domain;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class JobCandidateId implements Serializable {

    private UUID jobId;
    private UUID candidateId;

    public JobCandidateId() {
    }

    public JobCandidateId(UUID jobId, UUID candidateId) {
        this.jobId = jobId;
        this.candidateId = candidateId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JobCandidateId that)) {
            return false;
        }
        return Objects.equals(jobId, that.jobId) && Objects.equals(candidateId, that.candidateId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jobId, candidateId);
    }
}
