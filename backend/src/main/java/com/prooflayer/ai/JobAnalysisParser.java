package com.prooflayer.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Set;

public class JobAnalysisParser {

    static final String SCHEMA_PATH = "ai/prompts/job-analysis/v1/schema.json";

    private final ObjectMapper objectMapper;
    private final JsonSchema schema;

    public JobAnalysisParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.schema = loadSchema();
    }

    public JobAnalysisOutput parse(String rawContent) {
        if (rawContent == null || rawContent.isBlank()) {
            throw new AiException(AiException.RESPONSE_INVALID, "Ollama returned an empty job analysis");
        }
        String json = extractJson(rawContent);
        JsonNode tree;
        try {
            tree = objectMapper.readTree(json);
        } catch (JsonProcessingException exception) {
            throw new AiException(AiException.RESPONSE_INVALID, "Ollama returned malformed JSON", exception);
        }
        Set<ValidationMessage> errors = schema.validate(tree);
        if (!errors.isEmpty()) {
            throw new AiException(AiException.RESPONSE_SCHEMA_INVALID, "Ollama job analysis failed schema validation");
        }
        try {
            JobAnalysisOutput output = objectMapper.treeToValue(tree, JobAnalysisOutput.class);
            if (output.requirements() == null || output.requirements().isEmpty()) {
                throw new AiException(AiException.RESPONSE_INVALID, "Job analysis returned no requirements");
            }
            return output;
        } catch (JsonProcessingException exception) {
            throw new AiException(AiException.RESPONSE_INVALID, "Ollama returned an unreadable job analysis", exception);
        }
    }

    static String extractJson(String rawContent) {
        String trimmed = rawContent.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int fence = trimmed.lastIndexOf("```");
            if (firstNewline > 0 && fence > firstNewline) {
                trimmed = trimmed.substring(firstNewline + 1, fence).trim();
            }
        }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new AiException(AiException.RESPONSE_INVALID, "Ollama returned malformed JSON");
        }
        return trimmed.substring(start, end + 1);
    }

    private JsonSchema loadSchema() {
        ClassPathResource resource = new ClassPathResource(SCHEMA_PATH);
        try (InputStream inputStream = resource.getInputStream()) {
            JsonNode schemaNode = new ObjectMapper().readTree(inputStream);
            return JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012).getSchema(schemaNode);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to load job analysis schema", exception);
        }
    }
}
