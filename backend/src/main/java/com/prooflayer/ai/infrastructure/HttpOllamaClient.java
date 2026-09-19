package com.prooflayer.ai.infrastructure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.prooflayer.ai.AiException;
import com.prooflayer.ai.OllamaClient;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.ConnectException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class HttpOllamaClient implements OllamaClient {

    private final RestClient restClient;

    public HttpOllamaClient(String baseUrl, int timeoutMs) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    HttpOllamaClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public String chat(String model, String systemPrompt, String userPrompt) {
        ChatRequest request = new ChatRequest(
                model,
                List.of(
                        new ChatMessage("system", systemPrompt),
                        new ChatMessage("user", userPrompt)
                ),
                false,
                "json"
        );
        try {
            ChatResponse response = restClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(ChatResponse.class);
            if (response == null || (response.error() != null && !response.error().isBlank())) {
                throw new AiException(AiException.REQUEST_FAILED, "Ollama rejected the job analysis request");
            }
            if (response.message() == null || response.message().content() == null) {
                throw new AiException(AiException.RESPONSE_INVALID, "Ollama returned an empty job analysis");
            }
            return response.message().content();
        } catch (AiException exception) {
            throw exception;
        } catch (ResourceAccessException exception) {
            if (causedBy(exception, ConnectException.class)) {
                throw new AiException(AiException.PROVIDER_UNAVAILABLE, "Ollama is not reachable", exception);
            }
            if (causedBy(exception, TimeoutException.class) || messageContains(exception, "timed out")) {
                throw new AiException(AiException.REQUEST_FAILED, "Ollama timed out", exception);
            }
            throw new AiException(AiException.REQUEST_FAILED, "Ollama request failed", exception);
        } catch (RestClientException exception) {
            throw new AiException(AiException.REQUEST_FAILED, "Ollama request failed", exception);
        }
    }

    private static boolean causedBy(Throwable exception, Class<? extends Throwable> type) {
        Throwable current = exception;
        while (current != null) {
            if (type.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static boolean messageContains(Throwable exception, String fragment) {
        Throwable current = exception;
        while (current != null) {
            if (current.getMessage() != null && current.getMessage().toLowerCase().contains(fragment)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    public record ChatRequest(String model, List<ChatMessage> messages, boolean stream, String format) {
    }

    public record ChatMessage(String role, String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ChatResponse(ChatMessage message, String error) {
    }
}
