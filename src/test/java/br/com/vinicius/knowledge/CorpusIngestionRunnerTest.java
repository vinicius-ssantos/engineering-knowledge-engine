package br.com.vinicius.knowledge;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
 * Testes de integração para CorpusIngestionRunner.
 * Skipped sem KE_DSN. Usa inventário e documento sintéticos em diretório temporário.
 */
@SpringBootTest
@ActiveProfiles({"recuperacao-pgvector", "ingestao-corpus"})
@EnabledIfEnvironmentVariable(named = "KE_DSN", matches = ".+")
class CorpusIngestionRunnerTest {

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
        Path fixture;
        try {
            fixture = Files.createTempDirectory("ke-ingestao-fixture");
            Files.createDirectories(fixture.resolve("repo/docs"));
            Files.writeString(fixture.resolve("repo/docs/teste.md"), "Documento sintético para ingestão.");
            Files.writeString(fixture.resolve("inventario.json"), """
                {"documents":[{"repository":"repo","commit":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","path":"docs/teste.md"}]}
                """);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        r.add("ke.pilot-dir", fixture::toString);
        r.add("ke.inventario", () -> fixture.resolve("inventario.json").toString());
        String dsn = System.getenv("KE_DSN");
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

    @Test
    void runnerInserePeloMenos1Chunk() {
        // O runner executou no contexto via CommandLineRunner.run() durante o startup.
        // Verifica que o documento sintético foi indexado.
        int count = jdbc.queryForObject("SELECT COUNT(*) FROM fonte_chunk WHERE repositorio = ? AND caminho = ?", Integer.class, "repo", "docs/teste.md");
        assertTrue(count > 0, "runner nao inseriu nenhum chunk — verifique ke.pilot-dir");
    }
}
