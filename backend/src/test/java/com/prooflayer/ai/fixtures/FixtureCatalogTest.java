package com.prooflayer.ai.fixtures;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FixtureCatalogTest {

    @Test
    void missingFixtureIsUncheckedIoFailure() {
        FixtureCatalog catalog = new FixtureCatalog(new ObjectMapper());
        assertThatThrownBy(() -> catalog.load("does-not-exist.json", Object.class))
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining("does-not-exist.json");
    }
}
