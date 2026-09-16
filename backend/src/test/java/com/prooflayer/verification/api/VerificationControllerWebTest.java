package com.prooflayer.verification.api;

import com.prooflayer.access.PrototypeAccessInterceptor;
import com.prooflayer.reporting.application.ReportService;
import com.prooflayer.shared.api.ApiExceptionHandler;
import com.prooflayer.shared.api.WebConfig;
import com.prooflayer.verification.application.SessionService;
import com.prooflayer.verification.application.VerificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VerificationController.class)
@Import({WebConfig.class, PrototypeAccessInterceptor.class, ApiExceptionHandler.class})
class VerificationControllerWebTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private VerificationService verificationService;
    @MockitoBean
    private SessionService sessionService;
    @MockitoBean
    private ReportService reportService;
    @MockitoBean
    private com.prooflayer.triage.application.TriageService triageService;

    @Test
    void candidateCannotAccessRecruiterReport() throws Exception {
        mockMvc.perform(get("/api/v1/verifications/" + UUID.randomUUID() + "/report")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void candidateCannotAccessTriage() throws Exception {
        mockMvc.perform(get("/api/v1/verifications/" + UUID.randomUUID() + "/triage")
                        .header(PrototypeAccessInterceptor.ACTOR_HEADER, "CANDIDATE"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void mismatchedSessionHeaderIsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/sessions/" + UUID.randomUUID())
                        .header(PrototypeAccessInterceptor.SESSION_HEADER, UUID.randomUUID().toString()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void blankAnswerIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/sessions/" + UUID.randomUUID() + "/answers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answerText":"","durationSeconds":5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void createVerificationRejectsMissingIds() throws Exception {
        mockMvc.perform(post("/api/v1/verifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}
