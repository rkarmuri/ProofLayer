package com.prooflayer.access;

import com.prooflayer.shared.api.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PrototypeAccessInterceptorTest {

    private final PrototypeAccessInterceptor interceptor = new PrototypeAccessInterceptor();
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
    }

    @Test
    void candidateCannotReadRecruiterReport() {
        when(request.getRequestURI()).thenReturn("/api/v1/verifications/" + UUID.randomUUID() + "/report");
        when(request.getHeader(PrototypeAccessInterceptor.ACTOR_HEADER)).thenReturn("CANDIDATE");

        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("recruiter-only");
    }

    @Test
    void candidateCannotPostJobs() {
        when(request.getRequestURI()).thenReturn("/api/v1/jobs");
        when(request.getMethod()).thenReturn("POST");
        when(request.getHeader(PrototypeAccessInterceptor.ACTOR_HEADER)).thenReturn("CANDIDATE");

        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void candidateCanReadOwnSession() {
        UUID sessionId = UUID.randomUUID();
        when(request.getRequestURI()).thenReturn("/api/v1/sessions/" + sessionId);
        when(request.getHeader(PrototypeAccessInterceptor.ACTOR_HEADER)).thenReturn("CANDIDATE");
        when(request.getHeader(PrototypeAccessInterceptor.SESSION_HEADER)).thenReturn(sessionId.toString());

        assertThat(interceptor.preHandle(request, response, new Object())).isTrue();
    }

    @Test
    void mismatchedSessionHeaderIsDenied() {
        when(request.getRequestURI()).thenReturn("/api/v1/sessions/" + UUID.randomUUID());
        when(request.getHeader(PrototypeAccessInterceptor.SESSION_HEADER)).thenReturn(UUID.randomUUID().toString());

        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("another session");
    }

    @Test
    void candidateCannotReadReviewQueueOrTriage() {
        when(request.getRequestURI()).thenReturn("/api/v1/jobs/" + UUID.randomUUID() + "/review-queue");
        when(request.getHeader(PrototypeAccessInterceptor.ACTOR_HEADER)).thenReturn("CANDIDATE");

        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(ForbiddenException.class);

        when(request.getRequestURI()).thenReturn("/api/v1/verifications/" + UUID.randomUUID() + "/triage");
        assertThatThrownBy(() -> interceptor.preHandle(request, response, new Object()))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void recruiterCanAccessSkillMap() {
        when(request.getRequestURI()).thenReturn("/api/v1/jobs/" + UUID.randomUUID() + "/skill-map");
        when(request.getHeader(PrototypeAccessInterceptor.ACTOR_HEADER)).thenReturn("RECRUITER");

        assertThat(interceptor.preHandle(request, response, new Object())).isTrue();
    }
}
