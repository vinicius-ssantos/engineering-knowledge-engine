package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ContextApiControllerTest {

    @Mock HybridRetrievalService retrieval;
    @InjectMocks ContextApiController controller;

    MockMvc mvc;

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(controller, "maxResults", 10);
        ReflectionTestUtils.setField(controller, "maxBytesEgress", 50_000);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private static final String URL = "/api/contexto";

    @Test
    void identidadeVaziaRetorna403() throws Exception {
        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identity":"","scope":["repo1"],
                     "query":"q","repository":"repo1"}
                    """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.authorized").value(false))
            .andExpect(jsonPath("$.error").value("autorização negada"));
    }

    @Test
    void escopoVazioRetorna403() throws Exception {
        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identity":"user","scope":[],
                     "query":"q","repository":"repo1"}
                    """))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.authorized").value(false));
    }

    @Test
    void repositorioForaDoEscopoRetorna403() throws Exception {
        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identity":"user","scope":["outro"],
                     "query":"q","repository":"repo1"}
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    void consultaAutorizadaRetorna200ComChunks() throws Exception {
        when(retrieval.search(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new HybridRetrievalService.HybridResult(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "docs/README.md", 1, 10, "conteúdo do documento", 0.9
            )));

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identity":"user@example.com","scope":["repo1"],
                     "query":"como configurar","repository":"repo1"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authorized").value(true))
            .andExpect(jsonPath("$.chunks").isArray())
            .andExpect(jsonPath("$.chunks[0].path").value("docs/README.md"))
            .andExpect(jsonPath("$.totalResults").value(1))
            .andExpect(jsonPath("$.secretsRemoved").value(0));
    }

    @Test
    void segredoNoConteudoEhRemovido() throws Exception {
        String tokenGhp = "ghp_" + "A".repeat(36);
        when(retrieval.search(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of(new HybridRetrievalService.HybridResult(
                "repo1", "abc123def456abc123def456abc123def456abc1",
                "config.md", 1, 5, "token: " + tokenGhp, 0.8
            )));

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identity":"user","scope":["repo1"],
                     "query":"config","repository":"repo1"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.secretsRemoved").value(1))
            .andExpect(jsonPath("$.chunks[0].content").value("token: " + SecretsFilter.PLACEHOLDER));
    }

    @Test
    void consultaHashNaoExpoeClearText() throws Exception {
        when(retrieval.search(any(), any(), any(), anyInt(), anyInt()))
            .thenReturn(List.of());

        mvc.perform(post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"identity":"user","scope":["repo1"],
                     "query":"minha consulta secreta","repository":"repo1"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.queryHash").isString())
            .andExpect(result -> {
                String body = result.getResponse().getContentAsString();
                assert !body.contains("minha consulta secreta") : "consulta não deve aparecer na resposta";
            });
    }
}
