package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ContextoApiControllerTest {

    @Mock ServicoRecuperacaoHibrida recuperacao;
    @InjectMocks ContextoApiController controller;

    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private static final String URL = "/api/contexto";

    @Test
    void identidadeVaziaRetorna403() throws Exception {
        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identidade":"","escopo":["repo1"],
                     "consulta":"q","repositorio":"repo1"}
                    """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.autorizado").value(false))
            .andExpect(jsonPath("$.erro").value("autorização negada"));
    }

    @Test
    void escopoVazioRetorna403() throws Exception {
        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identidade":"user","escopo":[],
                     "consulta":"q","repositorio":"repo1"}
                    """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.autorizado").value(false));
    }

    @Test
    void repositorioForaDoEscopoRetorna403() throws Exception {
        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identidade":"user","escopo":["outro"],
                     "consulta":"q","repositorio":"repo1"}
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    void consultaAutorizadaRetorna200ComChunks() throws Exception {
        when(recuperacao.buscar(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new ServicoRecuperacaoHibrida.ResultadoHibrido(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "docs/README.md", 1, 10, "conteúdo do documento", 0.9
            )));

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identidade":"user@example.com","escopo":["repo1"],
                     "consulta":"como configurar","repositorio":"repo1"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.autorizado").value(true))
            .andExpect(jsonPath("$.chunks").isArray())
            .andExpect(jsonPath("$.chunks[0].caminho").value("docs/README.md"))
            .andExpect(jsonPath("$.totalResultados").value(1))
            .andExpect(jsonPath("$.segredosRemovidos").value(0));
    }

    @Test
    void segredoNoConteudoEhRemovido() throws Exception {
        String tokenGhp = "ghp_" + "A".repeat(36);
        when(recuperacao.buscar(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new ServicoRecuperacaoHibrida.ResultadoHibrido(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "config.md", 1, 5, "token: " + tokenGhp, 0.8
            )));

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identidade":"user","escopo":["repo1"],
                     "consulta":"config","repositorio":"repo1"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.segredosRemovidos").value(1))
            .andExpect(jsonPath("$.chunks[0].conteudo").value("token: " + FiltroSegredos.PLACEHOLDER));
    }

    @Test
    void consultaHashNaoExpoeClearText() throws Exception {
        when(recuperacao.buscar(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of());

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identidade":"user","escopo":["repo1"],
                     "consulta":"minha consulta secreta","repositorio":"repo1"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.consultaHash").isString())
            .andExpect(result -> {
                String body = result.getResponse().getContentAsString();
                assert !body.contains("minha consulta secreta") : "consulta não deve aparecer na resposta";
            });
    }
}
