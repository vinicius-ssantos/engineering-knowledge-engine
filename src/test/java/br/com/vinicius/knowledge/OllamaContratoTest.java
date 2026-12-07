package br.com.vinicius.knowledge;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OllamaContratoTest {
    private static final AtomicReference<String> corpo = new AtomicReference<>();
    private static final HttpServer servidor = iniciarServidor();

    private static HttpServer iniciarServidor() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/embed", exchange -> {
                try (exchange) {
                    corpo.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                    if (!"POST".equals(exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(405, -1);
                        return;
                    }
                    var resposta = """
                        {"model":"qwen3-embedding:0.6b","embeddings":[[0.6,0.8]],"total_duration":1,"load_duration":0,"prompt_eval_count":3}
                        """.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, resposta.length);
                    exchange.getResponseBody().write(resposta);
                }
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao iniciar servidor sintético", e);
        }
    }

    @DynamicPropertySource
    static void endpoint(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.ollama.base-url", () -> "http://127.0.0.1:" + servidor.getAddress().getPort());
    }

    @AfterAll
    static void encerrarServidor() {
        servidor.stop(0);
    }

    @Autowired EmbeddingProbe sonda;

    @Test
    void contratoHttpEnviaModeloConfiguradoEDecodificaVetor() {
        assertArrayEquals(new float[]{0.6f, 0.8f}, sonda.generate("Consulta sintética"), 0.00001f);
        assertNotNull(corpo.get());
        assertTrue(corpo.get().contains("\"num_ctx\":2048"));
        assertTrue(corpo.get().contains("\"truncate\":false"));
        assertTrue(corpo.get().contains("\"model\":\"qwen3-embedding:0.6b\""), "Modelo configurado não foi enviado");
        assertTrue(corpo.get().contains("Consulta sintética"));
    }
}
