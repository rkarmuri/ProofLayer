package com.prooflayer.ai;

public interface OllamaClient {

    String chat(String model, String systemPrompt, String userPrompt);
}
