package com.prooflayer.candidate.infrastructure;

import com.prooflayer.candidate.domain.JobCandidate;
import com.prooflayer.candidate.domain.JobCandidateId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JobCandidateRepository extends JpaRepository<JobCandidate, JobCandidateId> {

    List<JobCandidate> findByJobId(UUID jobId);
}
