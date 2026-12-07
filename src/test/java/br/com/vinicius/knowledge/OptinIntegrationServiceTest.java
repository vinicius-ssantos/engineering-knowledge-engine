package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OptinIntegrationServiceTest {

    @Mock HybridRetrievalService retrieval;
    @InjectMocks OptinIntegrationService servico;

    private static final OptinIntegrationService.KeQuery KE_PADRAO = new OptinIntegrationService.KeQuery(
        "user", List.of("repo1"), "query", "repo1",
        HybridRetrievalService.Mode.HYBRID, 60, 5
    );

    private static final OptinIntegrationService.ExternalSource GITHUB_FONTE =
        new OptinIntegrationService.ExternalSource("docs/readme.md", "conteúdo", "normativo", "repo1");

    @Test
    void optinDesabilitadoRetornaApenasExternas() {
        var resultado = servico.merge(List.of(GITHUB_FONTE), KE_PADRAO, false);

        assertEquals(1, resultado.size());
        assertEquals("externo", resultado.get(0).source());
        verifyNoInteractions(retrieval);
    }

    @Test
    void optinHabilitadoAdicionaChunksKe() {
        when(retrieval.search(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new HybridRetrievalService.HybridResult(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "api/guide.md", 1, 10, "guia de API", 0.9
            )));

        var resultado = servico.merge(List.of(GITHUB_FONTE), KE_PADRAO, true);

        assertEquals(2, resultado.size());
        assertEquals("externo", resultado.get(0).source());
        assertEquals("ke", resultado.get(1).source());
        assertEquals("api/guide.md", resultado.get(1).path());
    }

    @Test
    void optinHabilitadoDeduplicaCaminhosIguais() {
        when(retrieval.search(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new HybridRetrievalService.HybridResult(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "docs/readme.md", 1, 10, "mesmo arquivo", 0.9  // mesmo caminho do github
            )));

        var resultado = servico.merge(List.of(GITHUB_FONTE), KE_PADRAO, true);

        assertEquals(1, resultado.size(), "Duplicata deve ser ignorada");
        assertEquals("externo", resultado.get(0).source());
    }

    @Test
    void fallbackSilenciosoEmExcecao() {
        when(retrieval.search(any(), any(), any(), anyInt(), anyInt()))
            .thenThrow(new RuntimeException("DB indisponível"));

        var resultado = servico.merge(List.of(GITHUB_FONTE), KE_PADRAO, true);

        assertEquals(1, resultado.size(), "Deve retornar apenas externas em caso de exceção");
        assertEquals("externo", resultado.get(0).source());
    }

    @Test
    void externasSemOptinRetornaOrdemOriginal() {
        var e1 = new OptinIntegrationService.ExternalSource("a.md", "a", "normativo", "repo1");
        var e2 = new OptinIntegrationService.ExternalSource("b.md", "b", "normativo", "repo1");
        var resultado = servico.merge(List.of(e1, e2), KE_PADRAO, false);

        assertEquals("a.md", resultado.get(0).path());
        assertEquals("b.md", resultado.get(1).path());
    }
}
