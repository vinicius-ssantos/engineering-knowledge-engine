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

@SpringBootTest
@ActiveProfiles("recuperacao-pgvector")
@EnabledIfEnvironmentVariable(named = "KE_M1_DSN", matches = ".+")
class RecuperacaoPgVectorTest {

    // Servidor Ollama sintético: retorna vetor 1024-dim com 1.0 na posição 0 para qualquer texto.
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
        } catch (java.io.IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    @DynamicPropertySource
    static void configurar(DynamicPropertyRegistry r) {
        String dsn = System.getenv("KE_M1_DSN");
        if (dsn == null || dsn.isBlank()) return;
        try {
            var uri = new URI(dsn);
            r.add("spring.datasource.url", () ->
                "jdbc:postgresql://" + uri.getHost() + ":" + uri.getPort() + uri.getPath());
            String ui = uri.getUserInfo();
            if (ui != null) {
                int col = ui.indexOf(':');
                r.add("spring.datasource.username", () -> col >= 0 ? ui.substring(0, col) : ui);
                r.add("spring.datasource.password", () -> col >= 0 ? ui.substring(col + 1) : "");
            }
        } catch (Exception ignored) {}
        r.add("spring.ai.ollama.base-url",
            () -> "http://127.0.0.1:" + OLLAMA.getAddress().getPort());
    }

    @AfterAll
    static void fecharOllama() {
        OLLAMA.stop(0);
    }

    @Autowired ServicoIngestao ingestao;
    @Autowired ServicoRecuperacao recuperacao;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void limpar() {
        jdbc.update("TRUNCATE fonte_chunk RESTART IDENTITY");
    }

    @Test
    void indexaERecuperaUmChunk() {
        ingestao.indexar("repo-a", "a".repeat(40), "docs/readme.md", 1, 10,
                         "Spring AI integra modelos de linguagem ao Spring Boot", "digest-test");
        var r = recuperacao.buscar("framework IA para Spring", 5);
        assertEquals(1, r.size());
        assertEquals("repo-a", r.getFirst().repositorio());
        assertEquals("docs/readme.md", r.getFirst().caminho());
    }

    @Test
    void tabelaVaziaRetornaListaVazia() {
        assertTrue(recuperacao.buscar("qualquer consulta", 10).isEmpty());
    }

    @Test
    void limiteDeResultadosRespeitado() {
        for (int i = 1; i <= 5; i++) {
            ingestao.indexar("repo-a", "a".repeat(40), "docs/f" + i + ".md", i, i + 1,
                             "texto " + i, "digest-test");
        }
        assertEquals(3, recuperacao.buscar("consulta", 3).size());
    }

    @Test
    void ingestaoIdempotente() {
        ingestao.indexar("repo-a", "a".repeat(40), "docs/a.md", 1, 5, "java", "digest-test");
        ingestao.indexar("repo-a", "a".repeat(40), "docs/a.md", 1, 5, "java", "digest-test");
        assertEquals(1, recuperacao.buscar("java", 10).size());
    }
}
