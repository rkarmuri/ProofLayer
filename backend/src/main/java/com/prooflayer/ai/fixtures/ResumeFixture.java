package com.prooflayer.ai.fixtures;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ResumeFixture(
        @JsonProperty("originalFilename") String originalFilename,
        @JsonProperty("contentType") String contentType,
        @JsonProperty("storageReference") String storageReference,
        @JsonProperty("extractedText") String extractedText
) {
}
