package com.prooflayer.ai;

public class AiException extends RuntimeException {

    public static final String PROVIDER_UNAVAILABLE = "AI_PROVIDER_UNAVAILABLE";
    public static final String REQUEST_FAILED = "AI_REQUEST_FAILED";
    public static final String RESPONSE_INVALID = "AI_RESPONSE_INVALID";
    public static final String RESPONSE_SCHEMA_INVALID = "AI_RESPONSE_SCHEMA_INVALID";
    public static final String CONFIGURATION_INVALID = "AI_CONFIGURATION_INVALID";

    private final String code;

    public AiException(String code, String message) {
        super(message);
        this.code = code;
    }

    public AiException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
