package com.prooflayer.job.api;

import com.prooflayer.api.dto.ApiDtos.CandidateResponse;
import com.prooflayer.api.dto.ApiDtos.CreateCandidateRequest;
import com.prooflayer.api.dto.ApiDtos.CreateJobRequest;
import com.prooflayer.api.dto.ApiDtos.JobResponse;
import com.prooflayer.api.dto.ApiDtos.ResumeResponse;
import com.prooflayer.api.dto.ApiDtos.SkillMapPatchRequest;
import com.prooflayer.api.dto.ApiDtos.SkillMapResponse;
import com.prooflayer.api.dto.ApiDtos.TriageResponse;
import com.prooflayer.candidate.application.CandidateService;
import com.prooflayer.job.application.JobService;
import com.prooflayer.skillmap.application.SkillMapService;
import com.prooflayer.triage.application.TriageService;
import com.prooflayer.triage.domain.TriageState;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    private final JobService jobService;
    private final SkillMapService skillMapService;
    private final CandidateService candidateService;
    private final TriageService triageService;

    public JobController(
            JobService jobService,
            SkillMapService skillMapService,
            CandidateService candidateService,
            TriageService triageService
    ) {
        this.jobService = jobService;
        this.skillMapService = skillMapService;
        this.candidateService = candidateService;
        this.triageService = triageService;
    }

    @PostMapping
    public JobResponse create(@Valid @RequestBody CreateJobRequest request) {
        return jobService.create(request);
    }

    @GetMapping
    public List<JobResponse> list() {
        return jobService.list();
    }

    @GetMapping("/{jobId}")
    public JobResponse get(@PathVariable UUID jobId) {
        return jobService.get(jobId);
    }

    @PostMapping("/{jobId}/analyze")
    public SkillMapResponse analyze(@PathVariable UUID jobId) {
        return skillMapService.analyze(jobId);
    }

    @GetMapping("/{jobId}/skill-map")
    public SkillMapResponse skillMap(@PathVariable UUID jobId) {
        return skillMapService.get(jobId);
    }

    @PatchMapping("/{jobId}/skill-map")
    public SkillMapResponse patchSkillMap(@PathVariable UUID jobId, @RequestBody SkillMapPatchRequest request) {
        return skillMapService.patch(jobId, request);
    }

    @PostMapping("/{jobId}/candidates")
    public CandidateResponse addCandidate(@PathVariable UUID jobId, @Valid @RequestBody CreateCandidateRequest request) {
        return candidateService.addCandidate(jobId, request);
    }

    @GetMapping("/{jobId}/candidates")
    public List<CandidateResponse> candidates(@PathVariable UUID jobId) {
        return candidateService.listForJob(jobId);
    }

    @GetMapping("/{jobId}/review-queue")
    public List<TriageResponse> reviewQueue(
            @PathVariable UUID jobId,
            @RequestParam(required = false) TriageState state
    ) {
        return triageService.reviewQueue(jobId, state);
    }

    @PostMapping("/{jobId}/candidates/{candidateId}/resume")
    public ResumeResponse attachResume(@PathVariable UUID jobId, @PathVariable UUID candidateId) {
        return candidateService.attachMockResume(jobId, candidateId);
    }
}
