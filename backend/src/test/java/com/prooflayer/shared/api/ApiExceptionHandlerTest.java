package com.prooflayer.shared.api;

import com.prooflayer.ai.AiException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void notFoundMapsTo404() {
        var response = handler.notFound(new NotFoundException("missing"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().code()).isEqualTo("NOT_FOUND");
        assertThat(response.getBody().message()).isEqualTo("missing");
    }

    @Test
    void conflictMapsTo409() {
        var response = handler.conflict(new ConflictException("busy"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().code()).isEqualTo("CONFLICT");
    }

    @Test
    void forbiddenMapsTo403() {
        var response = handler.forbidden(new ForbiddenException("no"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().code()).isEqualTo("FORBIDDEN");
    }

    @Test
    void unprocessableMapsTo422() {
        var response = handler.unprocessable(new UnprocessableException("bad relation"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().code()).isEqualTo("UNPROCESSABLE");
    }

    @Test
    void aiUnavailableDoesNotExposeInternals() {
        var response = handler.ai(new AiException(AiException.PROVIDER_UNAVAILABLE, "socket details"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody().code()).isEqualTo(AiException.PROVIDER_UNAVAILABLE);
        assertThat(response.getBody().message()).contains("local AI provider is running");
        assertThat(response.getBody().message()).doesNotContain("socket details");
    }

    @Test
    void invalidAiResponseMapsTo422() {
        var response = handler.ai(new AiException(AiException.RESPONSE_INVALID, "malformed"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().message()).contains("invalid result");
    }
}
