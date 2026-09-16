package com.prooflayer.job.application;

import com.prooflayer.api.dto.ApiDtos.CreateJobRequest;
import com.prooflayer.job.domain.Job;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.job.infrastructure.JobRepository;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.support.Entities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;
    @InjectMocks
    private JobService jobService;

    private void stubSaveAssignsId() {
        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> {
            Job job = invocation.getArgument(0);
            if (job.getId() == null) {
                setField(job, "id", UUID.randomUUID());
            }
            return job;
        });
    }

    @Test
    void createPersistsTitleDescriptionAndRoleLevel() {
        stubSaveAssignsId();
        var created = jobService.create(new CreateJobRequest("Java Backend Engineer", "APIs", RoleLevel.MID_LEVEL));

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
        verify(jobRepository).save(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("Java Backend Engineer");
        assertThat(captor.getValue().getRoleLevel()).isEqualTo(RoleLevel.MID_LEVEL);
        assertThat(created.id()).isNotNull();
        assertThat(created.title()).isEqualTo("Java Backend Engineer");
    }

    @Test
    void getReturnsJobWhenPresent() {
        Job job = Entities.job();
        when(jobRepository.findById(job.getId())).thenReturn(Optional.of(job));

        assertThat(jobService.get(job.getId()).id()).isEqualTo(job.getId());
    }

    @Test
    void requireThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(jobRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobService.require(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Job not found");
    }

    @Test
    void listMapsAllJobs() {
        Job job = Entities.job();
        when(jobRepository.findAll()).thenReturn(List.of(job));

        assertThat(jobService.list()).extracting(item -> item.title()).containsExactly(job.getTitle());
    }
}
