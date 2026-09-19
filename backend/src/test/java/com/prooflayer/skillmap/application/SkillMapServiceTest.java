package com.prooflayer.skillmap.application;

import com.prooflayer.ai.AiException;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.JobAnalysisRequest;
import com.prooflayer.ai.application.AiRunRecorder;
import com.prooflayer.ai.fixtures.SkillMapFixture;
import com.prooflayer.api.dto.ApiDtos.SkillMapItemPatch;
import com.prooflayer.api.dto.ApiDtos.SkillMapPatchRequest;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.Job;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.domain.VerificationPriority;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class SkillMapServiceTest {

    @Mock
    private JobService jobService;
    @Mock
    private SkillMapItemRepository skillMapItemRepository;
    @Mock
    private AiProvider aiProvider;
    @Mock
    private AiRunRecorder aiRunRecorder;
    @InjectMocks
    private SkillMapService skillMapService;

    @Test
    void analyzeCreatesFixtureItemsWhenSkillMapIsEmpty() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.existsByJobId(job.getId())).thenReturn(false);
        when(aiProvider.generateStructured(eq(AiOperation.ANALYZE_JOB), any(JobAnalysisRequest.class), eq(SkillMapFixture.class)))
                .thenReturn(new SkillMapFixture(List.of(new SkillMapFixture.Item(
                        "Java",
                        RequiredOrPreferred.REQUIRED,
                        Importance.HIGH,
                        RoleLevel.MID_LEVEL,
                        "language",
                        VerificationPriority.HIGH,
                        "excerpt"
                ))));
        when(skillMapItemRepository.save(any(SkillMapItem.class))).thenAnswer(invocation -> {
            SkillMapItem item = invocation.getArgument(0);
            setField(item, "id", UUID.randomUUID());
            return item;
        });
        SkillMapItem persisted = Entities.skill(job, "Java");
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of(persisted));

        var response = skillMapService.analyze(job.getId());

        verify(skillMapItemRepository).save(any(SkillMapItem.class));
        assertThat(response.items()).extracting(item -> item.skillName()).containsExactly("Java");
        assertThat(response.items().getFirst().requiredOrPreferred()).isEqualTo(RequiredOrPreferred.REQUIRED);
    }

    @Test
    void analyzeDoesNotRegenerateWhenSkillMapAlreadyExists() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.existsByJobId(job.getId())).thenReturn(true);
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId()))
                .thenReturn(List.of(Entities.skill(job, "Java")));

        skillMapService.analyze(job.getId());

        verify(aiProvider, never()).generateStructured(any(), any(), any());
        verify(skillMapItemRepository, never()).save(any());
    }

    @Test
    void shouldNotPersistInvalidAiOutput() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.existsByJobId(job.getId())).thenReturn(false);
        when(aiProvider.generateStructured(eq(AiOperation.ANALYZE_JOB), any(JobAnalysisRequest.class), eq(SkillMapFixture.class)))
                .thenThrow(new AiException(AiException.RESPONSE_SCHEMA_INVALID, "bad schema"));

        assertThatThrownBy(() -> skillMapService.analyze(job.getId()))
                .isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.RESPONSE_SCHEMA_INVALID);

        verify(skillMapItemRepository, never()).save(any());
    }

    @Test
    void patchUpdatesPriorityOnExistingItem() {
        Job job = Entities.job();
        SkillMapItem java = Entities.skill(job, "Java");
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findById(java.getId())).thenReturn(Optional.of(java));
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of(java));

        skillMapService.patch(job.getId(), new SkillMapPatchRequest(List.of(
                new SkillMapItemPatch(java.getId(), null, null, null, null, null, VerificationPriority.LOW, null)
        )));

        assertThat(java.getVerificationPriority()).isEqualTo(VerificationPriority.LOW);
        assertThat(java.getRequiredOrPreferred()).isEqualTo(RequiredOrPreferred.REQUIRED);
    }

    @Test
    void patchAddsNewSkillByName() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(job.getId(), "Redis")).thenReturn(Optional.empty());
        when(skillMapItemRepository.save(any(SkillMapItem.class))).thenAnswer(invocation -> {
            SkillMapItem item = invocation.getArgument(0);
            setField(item, "id", UUID.randomUUID());
            return item;
        });
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of());

        skillMapService.patch(job.getId(), new SkillMapPatchRequest(List.of(
                new SkillMapItemPatch(
                        null,
                        "Redis",
                        RequiredOrPreferred.PREFERRED,
                        Importance.MEDIUM,
                        RoleLevel.MID_LEVEL,
                        "cache",
                        VerificationPriority.MEDIUM,
                        "nice to have"
                )
        )));

        verify(skillMapItemRepository).save(any(SkillMapItem.class));
    }

    @Test
    void patchRejectsItemFromAnotherJob() {
        Job job = Entities.job();
        Job other = Entities.job();
        SkillMapItem foreign = Entities.skill(other, "Java");
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findById(foreign.getId())).thenReturn(Optional.of(foreign));

        assertThatThrownBy(() -> skillMapService.patch(job.getId(), new SkillMapPatchRequest(List.of(
                new SkillMapItemPatch(foreign.getId(), null, null, null, null, null, VerificationPriority.LOW, null)
        )))).isInstanceOf(NotFoundException.class);
    }

    @Test
    void patchWithNullItemsIsNoop() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of());

        skillMapService.patch(job.getId(), new SkillMapPatchRequest(null));

        verify(skillMapItemRepository, never()).save(any());
    }

    @Test
    void getReturnsItemsForJob() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId()))
                .thenReturn(List.of(Entities.skill(job, "Java")));

        var response = skillMapService.get(job.getId());

        assertThat(response.jobId()).isEqualTo(job.getId());
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().getFirst().requiredOrPreferred()).isEqualTo(RequiredOrPreferred.REQUIRED);
    }

    @Test
    void patchUpdatesRequiredPreferredOnExistingSkillByName() {
        Job job = Entities.job();
        SkillMapItem java = Entities.skill(job, "Java");
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(job.getId(), "Java")).thenReturn(Optional.of(java));
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of(java));

        skillMapService.patch(job.getId(), new SkillMapPatchRequest(List.of(
                new SkillMapItemPatch(null, "Java", RequiredOrPreferred.PREFERRED, null, null, null, null, null)
        )));

        assertThat(java.getRequiredOrPreferred()).isEqualTo(RequiredOrPreferred.PREFERRED);
        verify(skillMapItemRepository, never()).save(any());
    }

    @Test
    void patchSkipsEntriesWithoutIdOrSkillName() {
        Job job = Entities.job();
        when(jobService.require(job.getId())).thenReturn(job);
        when(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).thenReturn(List.of());

        skillMapService.patch(job.getId(), new SkillMapPatchRequest(List.of(
                new SkillMapItemPatch(null, null, null, null, null, null, VerificationPriority.HIGH, null)
        )));

        verify(skillMapItemRepository, never()).findById(any());
    }
}
