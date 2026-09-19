package com.prooflayer.ai.fixtures;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

@Component
public class FixtureCatalog {

    private final ObjectMapper objectMapper;

    public FixtureCatalog(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <T> T load(String filename, Class<T> type) {
        ClassPathResource resource = new ClassPathResource("ai/fixtures/" + filename);
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, type);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to load fixture " + filename, exception);
        }
    }
}
