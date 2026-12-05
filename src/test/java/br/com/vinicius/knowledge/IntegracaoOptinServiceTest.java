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
class IntegracaoOptinServiceTest {

    @Mock ServicoRecuperacaoHibrida recuperacao;
    @InjectMocks IntegracaoOptinService servico;

    private static final IntegracaoOptinService.ConsultaKe KE_PADRAO = new IntegracaoOptinService.ConsultaKe(
        "user", List.of("repo1"), "query", "repo1",
        ServicoRecuperacaoHibrida.Modo.HIBRIDA, 60, 5
    );

    private static final IntegracaoOptinService.FonteExterna GITHUB_FONTE =
        new IntegracaoOptinService.FonteExterna("docs/readme.md", "conteúdo", "normativo", "repo1");

    @Test
    void optinDesabilitadoRetornaApenasExternas() {
        var resultado = servico.integrar(List.of(GITHUB_FONTE), KE_PADRAO, false);

        assertEquals(1, resultado.size());
        assertEquals("externo", resultado.get(0).fonte());
        verifyNoInteractions(recuperacao);
    }

    @Test
    void optinHabilitadoAdicionaChunksKe() {
        when(recuperacao.buscar(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new ServicoRecuperacaoHibrida.ResultadoHibrido(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "api/guide.md", 1, 10, "guia de API", 0.9
            )));

        var resultado = servico.integrar(List.of(GITHUB_FONTE), KE_PADRAO, true);

        assertEquals(2, resultado.size());
        assertEquals("externo", resultado.get(0).fonte());
        assertEquals("ke", resultado.get(1).fonte());
        assertEquals("api/guide.md", resultado.get(1).caminho());
    }

    @Test
    void optinHabilitadoDeduplicaCaminhosIguais() {
        when(recuperacao.buscar(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new ServicoRecuperacaoHibrida.ResultadoHibrido(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "docs/readme.md", 1, 10, "mesmo arquivo", 0.9  // mesmo caminho do github
            )));

        var resultado = servico.integrar(List.of(GITHUB_FONTE), KE_PADRAO, true);

        assertEquals(1, resultado.size(), "Duplicata deve ser ignorada");
        assertEquals("externo", resultado.get(0).fonte());
    }

    @Test
    void fallbackSilenciosoEmExcecao() {
        when(recuperacao.buscar(any(), any(), any(), anyInt(), anyInt()))
            .thenThrow(new RuntimeException("DB indisponível"));

        var resultado = servico.integrar(List.of(GITHUB_FONTE), KE_PADRAO, true);

        assertEquals(1, resultado.size(), "Deve retornar apenas externas em caso de exceção");
        assertEquals("externo", resultado.get(0).fonte());
    }

    @Test
    void externasSemOptinRetornaOrdemOriginal() {
        var e1 = new IntegracaoOptinService.FonteExterna("a.md", "a", "normativo", "repo1");
        var e2 = new IntegracaoOptinService.FonteExterna("b.md", "b", "normativo", "repo1");
        var resultado = servico.integrar(List.of(e1, e2), KE_PADRAO, false);

        assertEquals("a.md", resultado.get(0).caminho());
        assertEquals("b.md", resultado.get(1).caminho());
    }
}
