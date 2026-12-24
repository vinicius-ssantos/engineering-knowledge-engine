package br.com.vinicius.knowledge;

import java.nio.file.*;
import java.time.*;
import java.util.*;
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

class McpContextoControllerTest {
    static final String TOKEN = "x".repeat(40), SHA = "a".repeat(40), GEN = "b".repeat(64);
    @TempDir Path dir;
    Path arquivo;
    final ObjectMapper mapper = new ObjectMapper();
    final ServicoRecuperacaoHibrida recuperacao = mock(ServicoRecuperacaoHibrida.class);
    MockMvc mvc;

    @BeforeEach void setup() throws Exception {
        arquivo = dir.resolve("grants.json");
        gravar(false);
        var politica = new PoliticaAcessoKe(arquivo.toString(),
            Clock.fixed(Instant.parse("2026-12-10T00:00:00Z"), ZoneOffset.UTC));
        var tarefas = new TarefaContextoController(recuperacao, politica, mapper, () -> 0L);
        mvc = MockMvcBuilders.standaloneSetup(new McpContextoController(tarefas, politica, mapper, "hibrida")).build();
        when(recuperacao.buscarVerificado(anyString(), any(), any(), anyInt(), anyInt(), any())).thenReturn(List.of(
            TarefaContextoControllerTest.trecho("src/main/java/Cache.java", "codigo")));
    }
    void gravar(boolean revogado) throws Exception {
        var g = new PoliticaAcessoKe.Grant(HashesKe.sha256(TOKEN), "gateway", "owner/repo", SHA, GEN,
            "2030-01-01T00:00:00Z", revogado);
        Files.write(arquivo, mapper.writeValueAsBytes(new PoliticaAcessoKe.Politica(new PoliticaAcessoKe.Grant[]{g})));
    }
    ResultActions enviar(String token, String corpo) throws Exception {
        return mvc.perform(post("/mcp").header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }
    ResultActions chamar(Map<String,Object> argumentos) throws Exception {
        return enviar(TOKEN, mapper.writeValueAsString(Map.of("jsonrpc", "2.0", "id", 1, "method", "tools/call",
            "params", Map.of("name", "get_task_context", "arguments", argumentos))));
    }

    @Test void iniciaEListaFerramentaSomenteLeitura() throws Exception {
        enviar(TOKEN, "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\",\"params\":{\"protocolVersion\":\"2025-03-26\"}}")
            .andExpect(jsonPath("$.result.protocolVersion").value("2025-03-26"));
        enviar(TOKEN, "{\"jsonrpc\":\"2.0\",\"method\":\"notifications/initialized\"}").andExpect(status().isAccepted());
        enviar(TOKEN, "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\",\"params\":{}}")
            .andExpect(jsonPath("$.result.tools[0].name").value("get_task_context"))
            .andExpect(jsonPath("$.result.tools[0].annotations.content_trust_risk").value("untrusted"));
    }
    @Test void escopoVemDaConcessao() throws Exception {
        chamar(Map.of("tipo", "BUG", "objetivo", "corrigir atualizarCache"))
            .andExpect(jsonPath("$.result.isError").value(false))
            .andExpect(jsonPath("$.result.content[0].text").value(org.hamcrest.Matchers.containsString(SHA)));
        verify(recuperacao).buscarVerificado(anyString(), eq(new EscopoKe("owner/repo", SHA, GEN)),
            eq(ServicoRecuperacaoHibrida.Modo.HIBRIDA), anyInt(), anyInt(), any());
    }
    @Test void agenteNaoEscolheEscopo() throws Exception {
        chamar(Map.of("tipo", "BUG", "objetivo", "x", "repositorio", "outro/repo"))
            .andExpect(jsonPath("$.error.code").value(-32602));
        verifyNoInteractions(recuperacao);
    }
    @Test void credencialInvalidaRevogadaOuOrigemSaoNegadas() throws Exception {
        String lista = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\"}";
        enviar("y".repeat(40), lista).andExpect(status().isForbidden());
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + TOKEN).header("Origin", "http://exemplo.test")
            .contentType(MediaType.APPLICATION_JSON).content(lista)).andExpect(status().isForbidden());
        gravar(true);
        enviar(TOKEN, lista).andExpect(status().isForbidden());
        verifyNoInteractions(recuperacao);
    }
    @Test void erroDoCompiladorViraIsErrorSemConteudo() throws Exception {
        when(recuperacao.verificarSnapshot(any())).thenThrow(new ServicoRecuperacaoHibrida.SnapshotIndisponivel());
        chamar(Map.of("tipo", "BUG", "objetivo", "x atualizarCache"))
            .andExpect(jsonPath("$.result.isError").value(true))
            .andExpect(jsonPath("$.result.content[0].text").value(org.hamcrest.Matchers.containsString("STALE")));
        chamar(Map.of("objetivo", "sem tipo")).andExpect(jsonPath("$.result.isError").value(true));
    }
}
