package com.prooflayer.job.application;

import com.prooflayer.api.dto.ApiDtos.CreateJobRequest;
import com.prooflayer.api.dto.ApiDtos.JobResponse;
import com.prooflayer.job.domain.Job;
import com.prooflayer.job.infrastructure.JobRepository;
import com.prooflayer.shared.api.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional
    public JobResponse create(CreateJobRequest request) {
        Job job = jobRepository.save(new Job(request.title(), request.description(), request.roleLevel()));
        return toResponse(job);
    }

    @Transactional(readOnly = true)
    public JobResponse get(UUID jobId) {
        return toResponse(require(jobId));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> list() {
        return jobRepository.findAll().stream().map(JobService::toResponse).toList();
    }

    public Job require(UUID jobId) {
        return jobRepository.findById(jobId).orElseThrow(() -> new NotFoundException("Job not found"));
    }

    private static JobResponse toResponse(Job job) {
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getRoleLevel());
    }
}
