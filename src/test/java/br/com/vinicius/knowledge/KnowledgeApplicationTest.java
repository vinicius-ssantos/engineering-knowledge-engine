package br.com.vinicius.knowledge;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class KnowledgeApplicationTest {
    @Autowired EmbeddingModel model;
    @Autowired EmbeddingProbe sonda;

    @Test
    void contextoConfiguraModeloSemRede() {
        assertNotNull(model);
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "KE_LIVE_OLLAMA", matches = "true")
    void embeddingRealComDimensoesEsperadas() {
        var v = sonda.generate("Consulta sintética de arquitetura de software.");
        assertEquals(1024, v.length);
        double norm = 0;
        for (float n : v) {
            assertTrue(Float.isFinite(n));
            norm += (double)n * n;
        }
        assertTrue(norm > 0);
        System.out.printf("KE_M0_DIMENSOES=%d NORMA=%.5f%n", v.length, Math.sqrt(norm));
    }
}
