package com.prooflayer.candidate.application;

import com.prooflayer.ai.fixtures.FixtureCatalog;
import com.prooflayer.ai.fixtures.ResumeFixture;
import com.prooflayer.api.dto.ApiDtos.CreateCandidateRequest;
import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.candidate.domain.JobCandidate;
import com.prooflayer.candidate.domain.JobCandidateId;
import com.prooflayer.candidate.infrastructure.CandidateRepository;
import com.prooflayer.candidate.infrastructure.JobCandidateRepository;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.Job;
import com.prooflayer.resume.domain.Resume;
import com.prooflayer.resume.infrastructure.ResumeRepository;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.support.Entities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private JobService jobService;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private JobCandidateRepository jobCandidateRepository;
    @Mock
    private ResumeRepository resumeRepository;
    @Mock
    private FixtureCatalog fixtures;
    @InjectMocks
    private CandidateService candidateService;

    @Test
    void addCandidateCreatesPersonAndJobLink() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateRepository.findByEmailIgnoreCase("new@example.com")).thenReturn(Optional.empty());
        when(candidateRepository.saveAndFlush(any(Candidate.class))).thenAnswer(invocation -> {
            Candidate candidate = invocation.getArgument(0);
            setField(candidate, "id", UUID.randomUUID());
            return candidate;
        });
        when(jobCandidateRepository.existsById(any(JobCandidateId.class))).thenReturn(false);

        var response = candidateService.addCandidate(job.getId(), new CreateCandidateRequest("Ada", "new@example.com"));

        verify(jobCandidateRepository).save(any(JobCandidate.class));
        assertThat(response.name()).isEqualTo("Ada");
        assertThat(response.jobId()).isEqualTo(job.getId());
    }

    @Test
    void addCandidateReusesExistingEmailAndDoesNotDuplicateLink() {
        Job job = Entities.job();
        Candidate existing = Entities.candidate();
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateRepository.findByEmailIgnoreCase(existing.getEmail())).thenReturn(Optional.of(existing));
        when(jobCandidateRepository.existsById(new JobCandidateId(job.getId(), existing.getId()))).thenReturn(true);

        var response = candidateService.addCandidate(
                job.getId(),
                new CreateCandidateRequest(existing.getName(), existing.getEmail())
        );

        verify(candidateRepository, never()).saveAndFlush(any());
        verify(jobCandidateRepository, never()).save(any());
        assertThat(response.id()).isEqualTo(existing.getId());
    }

    @Test
    void attachMockResumeUsesFixtureStorageReference() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        when(jobService.require(job.getId())).thenReturn(job);
        when(candidateRepository.findById(candidate.getId())).thenReturn(Optional.of(candidate));
        when(fixtures.load("demo-resume.json", ResumeFixture.class)).thenReturn(new ResumeFixture(
                "demo.txt",
                "text/plain",
                "mock://resumes/demo.txt",
                "Java Spring"
        ));
        when(resumeRepository.save(any(Resume.class))).thenAnswer(invocation -> {
            Resume resume = invocation.getArgument(0);
            setField(resume, "id", UUID.randomUUID());
            return resume;
        });

        var response = candidateService.attachMockResume(job.getId(), candidate.getId());

        assertThat(response.storageReference()).isEqualTo("mock://resumes/demo.txt");
        assertThat(response.extractedText()).contains("Java");
        assertThat(response.candidateId()).isEqualTo(candidate.getId());
    }

    @Test
    void requireCandidateThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(candidateRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> candidateService.requireCandidate(id)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void listResumesMapsPersistedFiles() {
        Candidate candidate = Entities.candidate();
        Resume resume = Entities.resume(candidate);
        when(resumeRepository.findByCandidateId(candidate.getId())).thenReturn(List.of(resume));

        assertThat(candidateService.listResumes(candidate.getId()))
                .extracting(item -> item.storageReference())
                .containsExactly(resume.getStorageReference());
    }

    @Test
    void requireResumeThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(resumeRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> candidateService.requireResume(id)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void listForJobMapsLinkedCandidates() {
        Job job = Entities.job();
        Candidate candidate = Entities.candidate();
        when(jobService.require(job.getId())).thenReturn(job);
        when(jobCandidateRepository.findByJobId(job.getId())).thenReturn(List.of(new JobCandidate(job, candidate)));

        assertThat(candidateService.listForJob(job.getId())).extracting(item -> item.email())
                .containsExactly(candidate.getEmail());
    }
}
