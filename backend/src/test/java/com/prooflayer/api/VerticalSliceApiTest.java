package com.prooflayer.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.prooflayer.access.PrototypeAccessInterceptor;
import com.prooflayer.support.AbstractPostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class VerticalSliceApiTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void recruiterCandidateReportHappyPathAndGuards() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        String jobId = read(mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java Backend Engineer",
                                  "description": "Mock job description",
                                  "roleLevel": "MID_LEVEL"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleLevel").value("MID_LEVEL"))
                .andReturn()).get("id").asText();

        mockMvc.perform(post("/api/v1/jobs/" + jobId + "/analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5));

        JsonNode skillMap = read(mockMvc.perform(get("/api/v1/jobs/" + jobId + "/skill-map"))
                .andExpect(status().isOk())
                .andReturn());
        String javaSkillId = null;
        for (JsonNode item : skillMap.get("items")) {
            if ("Java".equals(item.get("skillName").asText())) {
                javaSkillId = item.get("id").asText();
            }
        }
        assertThat(javaSkillId).isNotBlank();

        mockMvc.perform(patch("/api/v1/jobs/" + jobId + "/skill-map")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"id":"%s","verificationPriority":"MEDIUM"}]}
                                """.formatted(javaSkillId)))
                .andExpect(status().isOk());

        String candidateId = read(mockMvc.perform(post("/api/v1/jobs/" + jobId + "/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Demo Candidate","email":"candidate+%s@example.com"}
                                """.formatted(suffix)))
                .andExpect(status().isOk())
                .andReturn()).get("id").asText();

        String resumeId = read(mockMvc.perform(post("/api/v1/jobs/" + jobId + "/candidates/" + candidateId + "/resume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.storageReference").exists())
                .andReturn()).get("id").asText();

        JsonNode verification = read(mockMvc.perform(post("/api/v1/verifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jobId":"%s","candidateId":"%s","resumeId":"%s"}
                                """.formatted(jobId, candidateId, resumeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").exists())
                .andReturn());
        String verificationId = verification.get("id").asText();
        String sessionId = verification.get("sessionId").asText();

        mockMvc.perform(post("/api/v1/verifications/" + verificationId + "/invite"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INVITED"));

        mockMvc.perform(get("/api/v1/jobs/" + jobId + "/review-queue")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].state").value("NOT_YET_ASSESSED"))
                .andExpect(jsonPath("$[0].reasons").isEmpty());

        mockMvc.perform(get("/api/v1/sessions/" + sessionId)
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionMode").value("VIDEO_EVIDENCE_LIMITED"))
                .andExpect(jsonPath("$.mockSession").value(true));

        mockMvc.perform(post("/api/v1/sessions/" + sessionId + "/consent")
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONSENTED"));

        mockMvc.perform(post("/api/v1/sessions/" + sessionId + "/start")
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(get("/api/v1/verifications/" + verificationId + "/triage")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("INCOMPLETE"));

        for (int i = 0; i < 6; i++) {
            mockMvc.perform(get("/api/v1/sessions/" + sessionId + "/current-question")
                            .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sessionComplete").value(false))
                    .andExpect(jsonPath("$.text").isString());
            mockMvc.perform(post("/api/v1/sessions/" + sessionId + "/answers")
                            .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"answerText":"Fixture answer %s","durationSeconds":20}
                                    """.formatted(i + 1)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/api/v1/sessions/" + sessionId + "/complete")
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/v1/sessions/" + sessionId + "/feedback")
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.glows[0]").exists())
                .andExpect(jsonPath("$.grows[0]").exists());

        JsonNode report = read(mockMvc.perform(get("/api/v1/verifications/" + verificationId + "/report")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallEvidence").value("MODERATE"))
                .andExpect(jsonPath("$.skillMatrix").isArray())
                .andExpect(jsonPath("$.interviewFocus.length()").value(3))
                .andReturn());
        assertThat(report.get("evidence")).isNotEmpty();
        boolean sawLambda = false;
        for (JsonNode item : report.get("evidence")) {
            if (item.get("skillName").asText().contains("Lambda")) {
                sawLambda = true;
                assertThat(item.get("answerText").asText()).contains("Fixture answer");
            }
        }
        assertThat(sawLambda).isTrue();
        boolean sawNotAssessedAsFailed = false;
        for (JsonNode row : report.get("skillMatrix")) {
            if ("NOT_ASSESSED".equals(row.get("status").asText())
                    && row.get("demonstratedLevel").asText().contains("FAIL")) {
                sawNotAssessedAsFailed = true;
            }
        }
        assertThat(sawNotAssessedAsFailed).isFalse();

        JsonNode triage = read(mockMvc.perform(get("/api/v1/verifications/" + verificationId + "/triage")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.reasons[0].reasonCode").exists())
                .andExpect(jsonPath("$.reasons[0].evidenceIds").isArray())
                .andReturn());
        assertThat(triage.get("attentionSummary").asText().toLowerCase()).doesNotContain("hire", "reject");
        boolean needsReviewHasReason = triage.get("reasons").size() > 0;
        assertThat(needsReviewHasReason).isTrue();
        boolean citedEvidence = false;
        for (JsonNode reason : triage.get("reasons")) {
            if (reason.get("evidenceIds").size() > 0) {
                citedEvidence = true;
            }
        }
        assertThat(citedEvidence).isTrue();

        mockMvc.perform(get("/api/v1/jobs/" + jobId + "/review-queue")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].state").value("NEEDS_REVIEW"));

        mockMvc.perform(get("/api/v1/jobs/" + jobId + "/review-queue")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/verifications/" + verificationId + "/triage")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/verifications/" + verificationId + "/decision")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "RECRUITER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"decision":"INTERVIEW","notes":"Advance to live interview"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("INTERVIEW"));

        mockMvc.perform(get("/api/v1/verifications/" + verificationId + "/report")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/sessions/" + sessionId + "/answers")
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answerText":"too late"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/sessions/" + sessionId + "/complete")
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, sessionId))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/sessions/" + sessionId)
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, UUID.randomUUID().toString()))
                .andExpect(status().isForbidden());
    }

    private JsonNode read(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
