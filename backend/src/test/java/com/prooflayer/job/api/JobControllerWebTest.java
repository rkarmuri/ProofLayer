package com.prooflayer.job.api;

import com.prooflayer.access.PrototypeAccessInterceptor;
import com.prooflayer.api.dto.ApiDtos.JobResponse;
import com.prooflayer.candidate.application.CandidateService;
import com.prooflayer.job.application.JobService;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.shared.api.ApiExceptionHandler;
import com.prooflayer.shared.api.WebConfig;
import com.prooflayer.skillmap.application.SkillMapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobController.class)
@Import({WebConfig.class, PrototypeAccessInterceptor.class, ApiExceptionHandler.class})
class JobControllerWebTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private JobService jobService;
    @MockitoBean
    private SkillMapService skillMapService;
    @MockitoBean
    private CandidateService candidateService;
    @MockitoBean
    private com.prooflayer.triage.application.TriageService triageService;

    @Test
    void createJobRejectsBlankTitle() throws Exception {
        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","description":"Build APIs","roleLevel":"MID_LEVEL"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void createJobReturnsPersistedShape() throws Exception {
        UUID id = UUID.randomUUID();
        when(jobService.create(any())).thenReturn(new JobResponse(id, "Java Engineer", "Build APIs", RoleLevel.MID_LEVEL));

        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Java Engineer","description":"Build APIs","roleLevel":"MID_LEVEL"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Java Engineer"))
                .andExpect(jsonPath("$.roleLevel").value("MID_LEVEL"));
    }

    @Test
    void candidateCannotCreateJob() throws Exception {
        mockMvc.perform(post("/api/v1/jobs")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Java Engineer","description":"Build APIs","roleLevel":"MID_LEVEL"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void candidateCannotReadReviewQueue() throws Exception {
        mockMvc.perform(get("/api/v1/jobs/" + UUID.randomUUID() + "/review-queue")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE"))
                .andExpect(status().isForbidden());
    }

    @Test
    void reviewQueueReturnsTriageRows() throws Exception {
        UUID jobId = UUID.randomUUID();
        UUID verificationId = UUID.randomUUID();
        when(triageService.reviewQueue(eq(jobId), isNull())).thenReturn(List.of(
                new com.prooflayer.api.dto.ApiDtos.TriageResponse(
                        verificationId,
                        "Demo Candidate",
                        UUID.randomUUID(),
                        com.prooflayer.triage.domain.TriageState.NOT_YET_ASSESSED,
                        "Verification has not produced evidence yet.",
                        com.prooflayer.evaluation.domain.EvidenceConfidence.NONE,
                        "v0.3-deterministic",
                        List.of()
                )
        ));

        mockMvc.perform(get("/api/v1/jobs/" + jobId + "/review-queue")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].state").value("NOT_YET_ASSESSED"))
                .andExpect(jsonPath("$[0].verificationId").value(verificationId.toString()));
    }
}
