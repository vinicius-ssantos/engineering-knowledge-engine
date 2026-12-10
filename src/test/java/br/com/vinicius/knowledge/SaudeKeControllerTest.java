package br.com.vinicius.knowledge;

import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SaudeKeControllerTest {
    final PoliticaAcessoKe politica=mock(PoliticaAcessoKe.class);
    final ServicoRecuperacaoHibrida recuperacao=mock(ServicoRecuperacaoHibrida.class);
    final EmbeddingKeV1 embedding=mock(EmbeddingKeV1.class);
    final SaudeKeController controller=new SaudeKeController(politica,recuperacao,embedding);
    final String repo="owner/repo",sha="a".repeat(40),gen="b".repeat(64),token="Bearer "+"x".repeat(40);
    final EscopoKe escopo=new EscopoKe(repo,sha,gen);

    @Test void liveNaoConsultaDependencias() {
        assertEquals("UP",controller.live().get("status"));
        verifyNoInteractions(politica,recuperacao,embedding);
    }
    @Test void negaSemGrant() {
        when(politica.autorizar(token,escopo)).thenReturn(Optional.empty());
        assertEquals(403,controller.ready(token,repo,sha,gen).getStatusCode().value());
        verifyNoInteractions(recuperacao,embedding);
    }
    @Test void readyExigeSnapshotEModelo() {
        when(politica.autorizar(token,escopo)).thenReturn(Optional.of(new PoliticaAcessoKe.Identidade("pilot")));
        when(recuperacao.verificarSnapshot(escopo)).thenReturn(Set.of("fixture"));
        assertEquals(200,controller.ready(token,repo,sha,gen).getStatusCode().value());
        verify(embedding).verificarDigest();
        doThrow(new IllegalStateException("private")).when(embedding).verificarDigest();
        var r=controller.ready(token,repo,sha,gen);
        assertEquals(503,r.getStatusCode().value());
        assertEquals("UNAVAILABLE",r.getBody().get("status"));
    }
    @Test void snapshotInvalidoNaoReady() {
        when(politica.autorizar(token,escopo)).thenReturn(Optional.of(new PoliticaAcessoKe.Identidade("pilot")));
        when(recuperacao.verificarSnapshot(escopo)).thenThrow(new ServicoRecuperacaoHibrida.SnapshotIndisponivel());
        assertEquals(503,controller.ready(token,repo,sha,gen).getStatusCode().value());
        verifyNoInteractions(embedding);
    }
    @Test void revogacaoDuranteReadiness() {
        when(politica.autorizar(token,escopo)).thenReturn(Optional.of(new PoliticaAcessoKe.Identidade("pilot")),Optional.empty());
        when(recuperacao.verificarSnapshot(escopo)).thenReturn(Set.of("fixture"));
        assertEquals(403,controller.ready(token,repo,sha,gen).getStatusCode().value());
    }
}
