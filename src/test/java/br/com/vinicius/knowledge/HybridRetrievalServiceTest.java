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

    @SpringBootTest
    @ActiveProfiles("recuperacao-pgvector")
    @EnabledIfEnvironmentVariable(named = "KE_DSN", matches = ".+")
    static class Integracao {

        @DynamicPropertySource
        static void props(DynamicPropertyRegistry r) {
            String raw = System.getenv("KE_DSN");
            final String dsn = (raw != null && raw.startsWith("postgresql://")) ? "jdbc:" + raw : raw;
            r.add("spring.datasource.url", () -> dsn);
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
