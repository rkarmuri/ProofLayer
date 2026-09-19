package com.prooflayer.ai.infrastructure;

import com.prooflayer.ai.AiException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpOllamaClientTest {

    @Test
    void shouldHandleOllamaUnavailable() {
        HttpOllamaClient client = new HttpOllamaClient("http://127.0.0.1:1", 500);
        assertThatThrownBy(() -> client.chat("llama3.2", "system", "user"))
                .isInstanceOf(AiException.class)
                .extracting(exception -> ((AiException) exception).getCode())
                .isEqualTo(AiException.PROVIDER_UNAVAILABLE);
    }

    @Test
    void shouldHandleOllamaTimeout() throws IOException {
        try (ServerSocket server = new ServerSocket(0)) {
            Thread acceptor = new Thread(() -> {
                try (Socket ignored = server.accept()) {
                    Thread.sleep(5_000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                } catch (IOException ignored) {
                    // expected when the client gives up
                }
            });
            acceptor.setDaemon(true);
            acceptor.start();
            HttpOllamaClient client = new HttpOllamaClient("http://127.0.0.1:" + server.getLocalPort(), 200);
            assertThatThrownBy(() -> client.chat("llama3.2", "system", "user"))
                    .isInstanceOf(AiException.class)
                    .extracting(exception -> ((AiException) exception).getCode())
                    .isEqualTo(AiException.REQUEST_FAILED);
        }
    }
}
