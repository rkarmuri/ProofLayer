package com.prooflayer.verification.api;

import com.prooflayer.api.dto.ApiDtos.AnswerResponse;
import com.prooflayer.api.dto.ApiDtos.CreateVerificationRequest;
import com.prooflayer.api.dto.ApiDtos.FeedbackResponse;
import com.prooflayer.api.dto.ApiDtos.QuestionResponse;
import com.prooflayer.api.dto.ApiDtos.RecruiterDecisionRequest;
import com.prooflayer.api.dto.ApiDtos.RecruiterReportResponse;
import com.prooflayer.api.dto.ApiDtos.SessionResponse;
import com.prooflayer.api.dto.ApiDtos.SubmitAnswerRequest;
import com.prooflayer.api.dto.ApiDtos.TriageResponse;
import com.prooflayer.api.dto.ApiDtos.VerificationResponse;
import com.prooflayer.reporting.application.ReportService;
import com.prooflayer.triage.application.TriageService;
import com.prooflayer.verification.application.SessionService;
import com.prooflayer.verification.application.VerificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class VerificationController {

    private final VerificationService verificationService;
    private final SessionService sessionService;
    private final ReportService reportService;
    private final TriageService triageService;

    public VerificationController(
            VerificationService verificationService,
            SessionService sessionService,
            ReportService reportService,
            TriageService triageService
    ) {
        this.verificationService = verificationService;
        this.sessionService = sessionService;
        this.reportService = reportService;
        this.triageService = triageService;
    }

    @PostMapping("/verifications")
    public VerificationResponse create(@Valid @RequestBody CreateVerificationRequest request) {
        return verificationService.create(request);
    }

    @GetMapping("/verifications/{verificationId}")
    public VerificationResponse get(@PathVariable UUID verificationId) {
        return verificationService.get(verificationId);
    }

    @PostMapping("/verifications/{verificationId}/invite")
    public VerificationResponse invite(@PathVariable UUID verificationId) {
        return verificationService.invite(verificationId);
    }

    @GetMapping("/verifications/{verificationId}/report")
    public RecruiterReportResponse report(@PathVariable UUID verificationId) {
        return reportService.getReport(verificationId);
    }

    @GetMapping("/verifications/{verificationId}/triage")
    public TriageResponse triage(@PathVariable UUID verificationId) {
        return triageService.getTriage(verificationId);
    }

    @PostMapping("/verifications/{verificationId}/decision")
    public RecruiterReportResponse decision(
            @PathVariable UUID verificationId,
            @Valid @RequestBody RecruiterDecisionRequest request
    ) {
        return reportService.recordDecision(verificationId, request);
    }

    @GetMapping("/sessions/{sessionId}")
    public SessionResponse session(@PathVariable UUID sessionId) {
        return sessionService.get(sessionId);
    }

    @PostMapping("/sessions/{sessionId}/consent")
    public SessionResponse consent(@PathVariable UUID sessionId) {
        return sessionService.consent(sessionId);
    }

    @PostMapping("/sessions/{sessionId}/start")
    public SessionResponse start(@PathVariable UUID sessionId) {
        return sessionService.start(sessionId);
    }

    @GetMapping("/sessions/{sessionId}/current-question")
    public QuestionResponse currentQuestion(@PathVariable UUID sessionId) {
        return sessionService.currentQuestion(sessionId);
    }

    @PostMapping("/sessions/{sessionId}/answers")
    public AnswerResponse answer(@PathVariable UUID sessionId, @Valid @RequestBody SubmitAnswerRequest request) {
        return sessionService.submitCurrentAnswer(sessionId, request);
    }

    @PostMapping("/sessions/{sessionId}/skip")
    public AnswerResponse skip(@PathVariable UUID sessionId) {
        return sessionService.skip(sessionId, null);
    }

    @PostMapping("/sessions/{sessionId}/complete")
    public SessionResponse complete(@PathVariable UUID sessionId) {
        return sessionService.complete(sessionId);
    }

    @GetMapping("/sessions/{sessionId}/feedback")
    public FeedbackResponse feedback(@PathVariable UUID sessionId) {
        return reportService.getFeedback(sessionId);
    }
}
