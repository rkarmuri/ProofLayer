package com.prooflayer.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JobAnalysisParserTest {

    private final JobAnalysisParser parser = new JobAnalysisParser(new ObjectMapper());

    @Test
    void shouldParseValidStructuredResponse() {
        JobAnalysisOutput output = parser.parse("""
                {
                  "requirements": [
                    {
                      "skill": "Java",
                      "importance": "HIGH",
                      "required": true,
                      "expectedLevel": "MID_LEVEL",
                      "competencyAreas": ["fundamentals"],
                      "sourceExcerpt": "Strong Java experience"
                    }
                  ]
                }
                """);
        assertThat(output.requirements()).hasSize(1);
        assertThat(output.requirements().getFirst().skill()).isEqualTo("Java");
        assertThat(output.requirements().getFirst().required()).isTrue();
    }

    @Test
    void shouldRejectMalformedJson() {
        assertThatThrownBy(() -> parser.parse("{not-json"))
                .isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.RESPONSE_INVALID);
    }

    @Test
    void shouldRejectInvalidEnum() {
        assertThatThrownBy(() -> parser.parse("""
                {
                  "requirements": [
                    {
                      "skill": "Java",
                      "importance": "CRITICAL",
                      "required": true,
                      "expectedLevel": "MID_LEVEL",
                      "competencyAreas": ["fundamentals"]
                    }
                  ]
                }
                """))
                .isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.RESPONSE_SCHEMA_INVALID);
    }

    @Test
    void shouldRejectMissingRequiredField() {
        assertThatThrownBy(() -> parser.parse("""
                {
                  "requirements": [
                    {
                      "importance": "HIGH",
                      "required": true,
                      "expectedLevel": "MID_LEVEL",
                      "competencyAreas": ["fundamentals"]
                    }
                  ]
                }
                """))
                .isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.RESPONSE_SCHEMA_INVALID);
    }
}
