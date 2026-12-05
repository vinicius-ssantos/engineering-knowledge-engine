package br.com.vinicius.knowledge;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração para IngestaoCorpusRunner.
 * Skipped sem KE_M1_DSN. Requer ke.pilot-dir apontando para o workspace com os repositórios do corpus.
 */
@SpringBootTest
@ActiveProfiles({"recuperacao-pgvector", "ingestao-corpus"})
@EnabledIfEnvironmentVariable(named = "KE_M1_DSN", matches = ".+")
class IngestaoCorpusRunnerTest {

    private static final HttpServer OLLAMA = iniciarOllama();

    private static HttpServer iniciarOllama() {
        try {
            var s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            s.createContext("/api/embed", e -> {
                try (e) {
                    var r = ("{\"model\":\"qwen3-embedding:0.6b\",\"embeddings\":[[1.0"
                            + ",0.0".repeat(1023) + "]]}")
                            .getBytes(StandardCharsets.UTF_8);
                    e.getResponseHeaders().set("Content-Type", "application/json");
                    e.sendResponseHeaders(200, r.length);
                    e.getResponseBody().write(r);
                }
            });
            s.start();
            return s;
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        String dsn = System.getenv("KE_M1_DSN");
        URI uri = URI.create(dsn.replace("postgresql://", "http://"));
        String jdbc = "jdbc:postgresql://" + uri.getHost() + ":" + uri.getPort() + uri.getPath();
        r.add("spring.datasource.url", () -> jdbc);
        String info = uri.getUserInfo();
        if (info != null && info.contains(":")) {
            r.add("spring.datasource.username", () -> info.split(":", 2)[0]);
            r.add("spring.datasource.password", () -> info.split(":", 2)[1]);
        }
        int ollamaPort = OLLAMA.getAddress().getPort();
        r.add("spring.ai.ollama.base-url", () -> "http://127.0.0.1:" + ollamaPort);
        r.add("spring.ai.ollama.embedding.options.model", () -> "qwen3-embedding:0.6b");
        r.add("spring.ai.ollama.embedding.options.num-ctx", () -> "2048");
    }

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void truncar() {
        jdbc.execute("TRUNCATE TABLE fonte_chunk");
    }

    @Test
    void runnerInserePeloMenos1Chunk() {
        // O runner executou no contexto via CommandLineRunner.run() durante o startup.
        // Verifica que ao menos 1 chunk foi inserido (corpus presente em ke.pilot-dir).
        int count = jdbc.queryForObject("SELECT COUNT(*) FROM fonte_chunk", Integer.class);
        assertTrue(count > 0, "runner nao inseriu nenhum chunk — verifique ke.pilot-dir");
    }
}
