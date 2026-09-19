package com.prooflayer.shared.api;

import com.prooflayer.ai.AiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError("NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> conflict(ConflictException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("CONFLICT", exception.getMessage()));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiError> forbidden(ForbiddenException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError("FORBIDDEN", exception.getMessage()));
    }

    @ExceptionHandler(UnprocessableException.class)
    public ResponseEntity<ApiError> unprocessable(UnprocessableException exception) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiError("UNPROCESSABLE", exception.getMessage()));
    }

    @ExceptionHandler(AiException.class)
    public ResponseEntity<ApiError> ai(AiException exception) {
        String message = switch (exception.getCode()) {
            case AiException.RESPONSE_INVALID, AiException.RESPONSE_SCHEMA_INVALID ->
                    "Job analysis returned an invalid result. The model output was rejected.";
            default ->
                    "Job analysis is currently unavailable. Verify that the configured local AI provider is running.";
        };
        HttpStatus status = switch (exception.getCode()) {
            case AiException.RESPONSE_INVALID, AiException.RESPONSE_SCHEMA_INVALID -> HttpStatus.UNPROCESSABLE_ENTITY;
            case AiException.CONFIGURATION_INVALID -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.SERVICE_UNAVAILABLE;
        };
        return ResponseEntity.status(status).body(new ApiError(exception.getCode(), message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("Invalid request");
        return ResponseEntity.badRequest().body(new ApiError("INVALID_REQUEST", message));
    }
}
