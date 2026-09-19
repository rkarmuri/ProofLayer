package com.prooflayer.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Locale;

@ConfigurationProperties(prefix = "prooflayer.ai")
public record AiProperties(
        String provider,
        String model,
        Ollama ollama
) {

    public AiProperties {
        if (provider == null || provider.isBlank()) {
            provider = "mock";
        } else {
            provider = provider.trim().toLowerCase(Locale.ROOT);
        }
        if (model == null || model.isBlank()) {
            model = "llama3.2";
        }
        if (ollama == null) {
            ollama = new Ollama("http://localhost:11434", 60_000);
        }
    }

    public record Ollama(String baseUrl, int timeoutMs) {
        public Ollama {
            if (baseUrl == null || baseUrl.isBlank()) {
                baseUrl = "http://localhost:11434";
            }
            if (timeoutMs <= 0) {
                timeoutMs = 60_000;
            }
        }
    }

    public boolean isMock() {
        return "mock".equalsIgnoreCase(provider);
    }

    public boolean isOllama() {
        return "ollama".equalsIgnoreCase(provider);
    }
}
