package com.prooflayer.skillmap.application;

import com.prooflayer.ai.AiException;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.JobAnalysisRequest;
import com.prooflayer.ai.application.AiRunRecorder;
import com.prooflayer.ai.domain.AiRunStatus;
import com.prooflayer.ai.fixtures.SkillMapFixture;
import com.prooflayer.api.dto.ApiDtos.SkillMapItemPatch;
import com.prooflayer.api.dto.ApiDtos.SkillMapItemResponse;
import com.prooflayer.api.dto.ApiDtos.SkillMapPatchRequest;
import com.prooflayer.api.dto.ApiDtos.SkillMapResponse;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.Job;
import com.prooflayer.shared.api.NotFoundException;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SkillMapService {

    private final JobService jobService;
    private final SkillMapItemRepository skillMapItemRepository;
    private final AiProvider aiProvider;
    private final AiRunRecorder aiRunRecorder;

    public SkillMapService(
            JobService jobService,
            SkillMapItemRepository skillMapItemRepository,
            AiProvider aiProvider,
            AiRunRecorder aiRunRecorder
    ) {
        this.jobService = jobService;
        this.skillMapItemRepository = skillMapItemRepository;
        this.aiProvider = aiProvider;
        this.aiRunRecorder = aiRunRecorder;
    }

    @Transactional
    public SkillMapResponse analyze(UUID jobId) {
        Job job = jobService.require(jobId);
        if (!skillMapItemRepository.existsByJobId(jobId)) {
            JobAnalysisRequest request = JobAnalysisRequest.from(job);
            long started = System.currentTimeMillis();
            SkillMapFixture fixture;
            try {
                fixture = aiProvider.generateStructured(AiOperation.ANALYZE_JOB, request, SkillMapFixture.class);
                if (fixture.items() == null || fixture.items().isEmpty()) {
                    throw new AiException(AiException.RESPONSE_INVALID, "Job analysis returned no requirements");
                }
                aiRunRecorder.record(AiOperation.ANALYZE_JOB, AiRunStatus.SUCCESS, null, System.currentTimeMillis() - started);
            } catch (AiException exception) {
                aiRunRecorder.recordFailure(AiOperation.ANALYZE_JOB, exception, System.currentTimeMillis() - started);
                throw exception;
            }
            for (SkillMapFixture.Item item : fixture.items()) {
                skillMapItemRepository.save(new SkillMapItem(
                        job,
                        item.skillName(),
                        item.requiredOrPreferred(),
                        item.importance(),
                        item.expectedRoleLevel(),
                        item.competencyAreas(),
                        item.verificationPriority(),
                        item.sourceExcerpt()
                ));
            }
        }
        return get(jobId);
    }

    @Transactional(readOnly = true)
    public SkillMapResponse get(UUID jobId) {
        jobService.require(jobId);
        List<SkillMapItemResponse> items = skillMapItemRepository.findByJobIdOrderBySkillNameAsc(jobId).stream()
                .map(SkillMapService::toResponse)
                .toList();
        return new SkillMapResponse(jobId, items);
    }

    @Transactional
    public SkillMapResponse patch(UUID jobId, SkillMapPatchRequest request) {
        Job job = jobService.require(jobId);
        if (request.items() == null) {
            return get(jobId);
        }
        for (SkillMapItemPatch patch : request.items()) {
            SkillMapItem item;
            if (patch.id() != null) {
                item = skillMapItemRepository.findById(patch.id())
                        .orElseThrow(() -> new NotFoundException("Skill map item not found"));
                if (!item.getJob().getId().equals(jobId)) {
                    throw new NotFoundException("Skill map item not found");
                }
            } else if (patch.skillName() != null) {
                item = skillMapItemRepository.findByJobIdAndSkillNameIgnoreCase(jobId, patch.skillName())
                        .orElseGet(() -> skillMapItemRepository.save(new SkillMapItem(
                                job,
                                patch.skillName(),
                                patch.requiredOrPreferred(),
                                patch.importance(),
                                patch.expectedRoleLevel() != null ? patch.expectedRoleLevel() : job.getRoleLevel(),
                                patch.competencyAreas(),
                                patch.verificationPriority(),
                                patch.sourceExcerpt()
                        )));
            } else {
                continue;
            }
            item.update(
                    patch.requiredOrPreferred() != null ? patch.requiredOrPreferred() : item.getRequiredOrPreferred(),
                    patch.importance() != null ? patch.importance() : item.getImportance(),
                    patch.expectedRoleLevel() != null ? patch.expectedRoleLevel() : item.getExpectedRoleLevel(),
                    patch.competencyAreas() != null ? patch.competencyAreas() : item.getCompetencyAreas(),
                    patch.verificationPriority() != null ? patch.verificationPriority() : item.getVerificationPriority(),
                    patch.sourceExcerpt() != null ? patch.sourceExcerpt() : item.getSourceExcerpt()
            );
        }
        return get(jobId);
    }

    private static SkillMapItemResponse toResponse(SkillMapItem item) {
        return new SkillMapItemResponse(
                item.getId(),
                item.getSkillName(),
                item.getRequiredOrPreferred(),
                item.getImportance(),
                item.getExpectedRoleLevel(),
                item.getCompetencyAreas(),
                item.getVerificationPriority(),
                item.getSourceExcerpt()
        );
    }
}
