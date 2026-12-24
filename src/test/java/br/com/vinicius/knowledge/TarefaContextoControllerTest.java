package br.com.vinicius.knowledge;

import br.com.vinicius.knowledge.CompiladorContexto.Categoria;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TarefaContextoControllerTest {
    static final String TOKEN = "x".repeat(40), SHA = "a".repeat(40), GEN = "b".repeat(64);
    @TempDir Path dir;
    Path arquivo;
    final ObjectMapper mapper = new ObjectMapper();
    final ServicoRecuperacaoHibrida recuperacao = mock(ServicoRecuperacaoHibrida.class);
    final AtomicLong relogio = new AtomicLong();
    MockMvc mvc;

    @BeforeEach void setup() throws Exception {
        arquivo = dir.resolve("grants.json");
        gravar(false);
        var politica = new PoliticaAcessoKe(arquivo.toString(),
            Clock.fixed(Instant.parse("2026-12-10T00:00:00Z"), ZoneOffset.UTC));
        mvc = MockMvcBuilders.standaloneSetup(
            new TarefaContextoController(recuperacao, politica, mapper, relogio::get)).build();
    }
    void gravar(boolean revogado) throws Exception {
        var g = new PoliticaAcessoKe.Grant(HashesKe.sha256(TOKEN), "consumer", "owner/repo", SHA, GEN,
            "2030-01-01T00:00:00Z", revogado);
        Files.write(arquivo, mapper.writeValueAsBytes(new PoliticaAcessoKe.Politica(new PoliticaAcessoKe.Grant[]{g})));
    }
    static ServicoRecuperacaoHibrida.ResultadoHibrido trecho(String caminho, String texto) {
        return new ServicoRecuperacaoHibrida.ResultadoHibrido("owner/repo", SHA, GEN, caminho, 1, 2, texto,
            HashesKe.sha256(texto), EmbeddingKeV1.DIGEST, ServicoRecuperacaoHibrida.TRANSFORMACAO, 0.5);
    }
    void retornar(ServicoRecuperacaoHibrida.ResultadoHibrido... r) {
        when(recuperacao.buscarVerificado(anyString(), any(), any(), anyInt(), anyInt(), any())).thenReturn(List.of(r));
    }
    Map<String,Object> corpo() {
        var m = new LinkedHashMap<String,Object>();
        m.put("schemaVersion", 1); m.put("tarefaRef", "BUG-1"); m.put("tipo", "BUG");
        m.put("objetivo", "corrigir atualizarCache quando expira"); m.put("repositorio", "owner/repo");
        m.put("commitSha", SHA); m.put("geracao", GEN); m.put("modo", "lexical");
        return m;
    }
    ResultActions chamar(Map<String,Object> corpo) throws Exception {
        return mvc.perform(post("/api/v1/tarefa/contexto").header("Authorization", "Bearer " + TOKEN)
            .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsBytes(corpo)));
    }

    @Test void completoSemDuplicarEComPlanoLimitado() throws Exception {
        retornar(trecho("src/main/java/Cache.java", "codigo"), trecho("src/test/java/CacheTest.java", "teste"));
        chamar(corpo()).andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(jsonPath("$.status").value("COMPLETE")).andExpect(jsonPath("$.evidencias.length()").value(2))
            .andExpect(jsonPath("$.orcamento.tokenCountMethod").value("UNKNOWN"));
        verify(recuperacao).buscarVerificado(eq("atualizarCache"), any(), eq(ServicoRecuperacaoHibrida.Modo.LEXICAL), anyInt(), anyInt(), any());
        verify(recuperacao, times(2)).verificarSnapshot(any());
    }
    @Test void categoriaObrigatoriaAusente() throws Exception {
        retornar(trecho("src/main/java/Cache.java", "codigo"));
        chamar(corpo()).andExpect(jsonPath("$.status").value("INSUFFICIENT_EVIDENCE"))
            .andExpect(jsonPath("$.lacunas[0]").value("categoria obrigatória TESTE: MISSING"));
    }
    @Test void orcamentoOmiteTrechoInteiro() throws Exception {
        retornar(trecho("src/main/java/Cache.java", "codigo"), trecho("src/test/java/CacheTest.java", "é".repeat(3000)));
        var corpo = corpo();
        corpo.put("maxBytes", 4096);
        chamar(corpo).andExpect(jsonPath("$.status").value("BUDGET_EXHAUSTED"))
            .andExpect(jsonPath("$.evidencias.length()").value(1)).andExpect(jsonPath("$.orcamento.omitidas").value(1))
            .andExpect(r -> assertTrue(r.getResponse().getContentAsByteArray().length <= 4096));
    }
    @Test void prazoEsgotadoNaoConsulta() throws Exception {
        var passo = new AtomicLong();
        var politica = new PoliticaAcessoKe(arquivo.toString(),
            Clock.fixed(Instant.parse("2026-12-10T00:00:00Z"), ZoneOffset.UTC));
        mvc = MockMvcBuilders.standaloneSetup(new TarefaContextoController(recuperacao, politica, mapper,
            () -> passo.getAndAdd(60_000_000_000L))).build();
        chamar(corpo()).andExpect(jsonPath("$.status").value("INSUFFICIENT_EVIDENCE"))
            .andExpect(jsonPath("$.consultas[0].status").value("NOT_SEARCHED"));
        verify(recuperacao, never()).buscarVerificado(anyString(), any(), any(), anyInt(), anyInt(), any());
    }
    @Test void escopoForjadoEEntradaInvalida() throws Exception {
        var outro = corpo();
        outro.put("repositorio", "other/repo");
        chamar(outro).andExpect(status().isForbidden());
        for (var campo : Map.of("schemaVersion", 2, "tipo", "DEPLOY", "maxBytes", 10, "identidade", "admin",
                "commitSha", "main").entrySet()) {
            var c = corpo();
            c.put(campo.getKey(), campo.getValue());
            chamar(c).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(recuperacao);
    }
    @Test void revogacaoDuranteMontagemNaoVazaConteudo() throws Exception {
        when(recuperacao.buscarVerificado(anyString(), any(), any(), anyInt(), anyInt(), any())).thenAnswer(i -> {
            gravar(true);
            return List.of(trecho("src/main/java/Cache.java", "conteudoprivado"));
        });
        chamar(corpo()).andExpect(status().isForbidden())
            .andExpect(r -> assertFalse(r.getResponse().getContentAsString().contains("conteudoprivado")));
    }
    @Test void geracaoIndisponivel() throws Exception {
        when(recuperacao.buscarVerificado(anyString(), any(), any(), anyInt(), anyInt(), any()))
            .thenThrow(new ServicoRecuperacaoHibrida.SnapshotIndisponivel());
        chamar(corpo()).andExpect(status().isConflict()).andExpect(jsonPath("$.status").value("STALE"));
    }
    @Test void somenteObjetivoUsaSemantica() throws Exception {
        var corpo = corpo();
        corpo.put("modo", "hibrida");
        retornar();
        chamar(corpo).andExpect(jsonPath("$.consultas[0].modo").value("hibrida"))
            .andExpect(jsonPath("$.consultas[1].modo").value("lexical"));
        verify(recuperacao).buscarVerificado(anyString(), any(), eq(ServicoRecuperacaoHibrida.Modo.HIBRIDA),
            anyInt(), anyInt(), any());
    }
    @Test void geracaoAlteradaDuranteOPlanoNaoVaza() throws Exception {
        retornar(trecho("src/main/java/Cache.java", "conteudoprivado"));
        when(recuperacao.verificarSnapshot(any())).thenReturn(Set.of())
            .thenThrow(new ServicoRecuperacaoHibrida.SnapshotIndisponivel());
        chamar(corpo()).andExpect(status().isConflict())
            .andExpect(r -> assertFalse(r.getResponse().getContentAsString().contains("conteudoprivado")));
    }
    @Test void classificacaoPorCaminho() {
        assertEquals(Categoria.DECISAO, CompiladorContexto.classificar("docs/adr/0001-x.md"));
        assertEquals(Categoria.REQUISITO, CompiladorContexto.classificar("openspec/specs/a/spec.md"));
        assertEquals(Categoria.RESTRICAO, CompiladorContexto.classificar("AGENTS.md"));
        assertEquals(Categoria.CONTRATO, CompiladorContexto.classificar("docs/CONTRATO-PRODUTO-KE-V1.md"));
    }
}
