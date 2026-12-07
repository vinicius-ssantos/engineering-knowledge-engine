package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

class HybridRetrievalServiceTest {

    @Test
    void rrfRejeitaKNegativoECalculaSemEstouro() {
        assertThrows(IllegalArgumentException.class,
            () -> HybridRetrievalService.rrfFusion(List.of("a"), List.of(), -1));
        double score = HybridRetrievalService.rrfFusion(List.of("a"), List.of(), Integer.MAX_VALUE).get("a");
        org.junit.jupiter.api.Assertions.assertTrue(Double.isFinite(score));
        org.junit.jupiter.api.Assertions.assertTrue(score > 0);
    }

    // ---- RRF offline (sem banco) ----

    @Test
    void fusaoRrfCombinaDoisRankings() {
        var lexical = List.of("a.md", "b.md", "c.md");
        var vector = List.of("b.md", "a.md", "d.md");
        var resultado = HybridRetrievalService.rrfFusion(lexical, vector, 60);

        // b.md aparece em 2º e 1º → score alto; deve ficar nas primeiras posições
        var chaves = List.copyOf(resultado.keySet());
        assertTrue(chaves.contains("a.md"));
        assertTrue(chaves.contains("b.md"));
        assertTrue(chaves.contains("c.md"));
        assertTrue(chaves.contains("d.md"));

        // score deve ser >= 1/(60+1) para todo elemento
        resultado.values().forEach(s -> assertTrue(s > 0, "Score deve ser positivo"));
    }

    @Test
    void fusaoRrfRankingUnicoRetornaProporcional() {
        var lexical = List.of("x.md", "y.md");
        var vector = List.of("x.md");
        var resultado = HybridRetrievalService.rrfFusion(lexical, vector, 60);

        // x.md aparece nos dois rankings → score maior que y.md
        double scoreX = resultado.get("x.md");
        double scoreY = resultado.get("y.md");
        assertTrue(scoreX > scoreY, "x.md deve ter score maior por aparecer em dois rankings");
    }

    @Test
    void fusaoRrfRankingsVaziosRetornaVazio() {
        var r = HybridRetrievalService.rrfFusion(List.of(), List.of(), 60);
        assertTrue(r.isEmpty());
    }

    @Test
    void fusaoRrfOrdenadoDecrescente() {
        var lexical = List.of("a.md", "b.md");
        var vector = List.of("a.md", "b.md");
        var resultado = HybridRetrievalService.rrfFusion(lexical, vector, 60);
        var scores = List.copyOf(resultado.values());
        for (int i = 1; i < scores.size(); i++) {
            assertTrue(scores.get(i - 1) >= scores.get(i), "Deve estar em ordem decrescente");
        }
    }

    @Test
    void searchLimiteZeroLancaExcecao() {
        var service = new HybridRetrievalService(null, null);
        assertThrows(IllegalArgumentException.class,
            () -> service.search("q", "repo", HybridRetrievalService.Mode.HYBRID, 60, 0));
    }

    @Test
    void searchLimite21LancaExcecao() {
        var service = new HybridRetrievalService(null, null);
        assertThrows(IllegalArgumentException.class,
            () -> service.search("q", "repo", HybridRetrievalService.Mode.HYBRID, 60, 21));
    }

    @Test
    void fusaoRrfItemUnicoRetornaScoreCorreto() {
        var r = HybridRetrievalService.rrfFusion(List.of("x.md"), List.of(), 60);
        assertEquals(1, r.size());
        assertEquals(1.0 / 61.0, r.get("x.md"), 1e-10);
    }

    // ---- Integração com banco (guarda KE_DSN) ----

    @org.junit.jupiter.api.Nested
    @SpringBootTest
    @ActiveProfiles("recuperacao-pgvector")
    @EnabledIfEnvironmentVariable(named = "KE_DSN", matches = ".+")
    class Integracao {

        private static final com.sun.net.httpserver.HttpServer OLLAMA = iniciarOllama();

        private static com.sun.net.httpserver.HttpServer iniciarOllama() {
            try {
                var server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
                server.createContext("/api/embed", exchange -> {
                    try (exchange) {
                        byte[] body = ("{\"model\":\"qwen3-embedding:0.6b\",\"embeddings\":[[1.0" + ",0.0".repeat(1023) + "]]}")
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.sendResponseHeaders(200, body.length);
                        exchange.getResponseBody().write(body);
                    }
                });
                server.start();
                return server;
            } catch (java.io.IOException e) {
                throw new IllegalStateException(e);
            }
        }

        @org.junit.jupiter.api.AfterAll
        static void fecharOllama() { OLLAMA.stop(0); }

        @DynamicPropertySource
        static void props(DynamicPropertyRegistry r) {
            String raw = System.getenv("KE_DSN");
            var uri = java.net.URI.create(raw);
            final String dsn = "jdbc:postgresql://" + uri.getHost() + ":" + uri.getPort() + uri.getPath();
            r.add("spring.datasource.url", () -> dsn);
            if (uri.getUserInfo() != null) {
                String[] credentials = uri.getUserInfo().split(":", 2);
                r.add("spring.datasource.username", () -> credentials[0]);
                r.add("spring.datasource.password", () -> credentials.length > 1 ? credentials[1] : "");
            }
            r.add("spring.ai.ollama.base-url", () -> "http://127.0.0.1:" + OLLAMA.getAddress().getPort());
        }

        @Autowired
        HybridRetrievalService hibrida;

        @Test
        void buscarHibridaNaoLancaExcecao() {
            assertDoesNotThrow(() -> hibrida.search(
                "configuração kafka", "engineering-knowledge-engine",
                HybridRetrievalService.Mode.HYBRID,
                HybridRetrievalService.K_RRF_DEFAULT, 5
            ));
        }
    }
}
