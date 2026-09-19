package com.prooflayer.candidate.application;

import com.prooflayer.ai.fixtures.FixtureCatalog;
import com.prooflayer.ai.fixtures.ResumeFixture;
import com.prooflayer.api.dto.ApiDtos.CandidateResponse;
import com.prooflayer.api.dto.ApiDtos.CreateCandidateRequest;
import com.prooflayer.api.dto.ApiDtos.ResumeResponse;
import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.candidate.domain.JobCandidate;
import com.prooflayer.candidate.infrastructure.CandidateRepository;
import com.prooflayer.candidate.infrastructure.JobCandidateRepository;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.Job;
import com.prooflayer.resume.domain.Resume;
import com.prooflayer.resume.infrastructure.ResumeRepository;
import com.prooflayer.shared.api.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CandidateService {

    private final JobService jobService;
    private final CandidateRepository candidateRepository;
    private final JobCandidateRepository jobCandidateRepository;
    private final ResumeRepository resumeRepository;
    private final FixtureCatalog fixtures;

    public CandidateService(
            JobService jobService,
            CandidateRepository candidateRepository,
            JobCandidateRepository jobCandidateRepository,
            ResumeRepository resumeRepository,
            FixtureCatalog fixtures
    ) {
        this.jobService = jobService;
        this.candidateRepository = candidateRepository;
        this.jobCandidateRepository = jobCandidateRepository;
        this.resumeRepository = resumeRepository;
        this.fixtures = fixtures;
    }

    @Transactional
    public CandidateResponse addCandidate(UUID jobId, CreateCandidateRequest request) {
        Job job = jobService.require(jobId);
        Candidate candidate = candidateRepository.findByEmailIgnoreCase(request.email())
                .orElseGet(() -> candidateRepository.saveAndFlush(new Candidate(request.name(), request.email())));
        JobCandidate link = new JobCandidate(job, candidate);
        if (!jobCandidateRepository.existsById(new com.prooflayer.candidate.domain.JobCandidateId(job.getId(), candidate.getId()))) {
            jobCandidateRepository.save(link);
        }
        return new CandidateResponse(candidate.getId(), jobId, candidate.getName(), candidate.getEmail());
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> listForJob(UUID jobId) {
        jobService.require(jobId);
        return jobCandidateRepository.findByJobId(jobId).stream()
                .map(link -> new CandidateResponse(
                        link.getCandidate().getId(),
                        jobId,
                        link.getCandidate().getName(),
                        link.getCandidate().getEmail()
                ))
                .toList();
    }

    @Transactional
    public ResumeResponse attachMockResume(UUID jobId, UUID candidateId) {
        jobService.require(jobId);
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidate not found"));
        ResumeFixture fixture = fixtures.load("demo-resume.json", ResumeFixture.class);
        Resume resume = resumeRepository.save(new Resume(
                candidate,
                fixture.originalFilename(),
                fixture.contentType(),
                fixture.storageReference(),
                fixture.extractedText()
        ));
        return toResumeResponse(resume);
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> listResumes(UUID candidateId) {
        return resumeRepository.findByCandidateId(candidateId).stream().map(CandidateService::toResumeResponse).toList();
    }

    public Resume requireResume(UUID resumeId) {
        return resumeRepository.findById(resumeId).orElseThrow(() -> new NotFoundException("Resume not found"));
    }

    public Candidate requireCandidate(UUID candidateId) {
        return candidateRepository.findById(candidateId).orElseThrow(() -> new NotFoundException("Candidate not found"));
    }

    private static ResumeResponse toResumeResponse(Resume resume) {
        return new ResumeResponse(
                resume.getId(),
                resume.getCandidate().getId(),
                resume.getOriginalFilename(),
                resume.getContentType(),
                resume.getStorageReference(),
                resume.getExtractedText()
        );
    }
}
