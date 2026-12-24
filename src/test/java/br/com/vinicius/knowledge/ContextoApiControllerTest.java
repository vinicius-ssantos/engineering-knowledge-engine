package br.com.vinicius.knowledge;

import java.nio.file.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ContextoApiControllerTest {
    static final String URL="/api/v1/contexto", TOKEN="x".repeat(40), SHA="a".repeat(40), GEN="b".repeat(64);
    static final EscopoKe SCOPE=new EscopoKe("owner/repo",SHA,GEN);
    @TempDir Path dir;
    Path arquivo;
    ObjectMapper mapper=new ObjectMapper();
    ServicoRecuperacaoHibrida recuperacao;
    MockMvc mvc;

    @BeforeEach void setup() throws Exception {
        arquivo=dir.resolve("grants.json");
        gravar(false,"2030-01-01T00:00:00Z");
        var politica=new PoliticaAcessoKe(arquivo.toString(),Clock.fixed(
            Instant.parse("2026-12-10T00:00:00Z"),ZoneOffset.UTC));
        recuperacao=mock(ServicoRecuperacaoHibrida.class);
        mvc=MockMvcBuilders.standaloneSetup(new ContextoApiController(recuperacao,politica,mapper)).build();
    }
    void gravar(boolean revoked,String expires) throws Exception {
        var g=new PoliticaAcessoKe.Grant(HashesKe.sha256(TOKEN),"consumer","owner/repo",SHA,GEN,expires,revoked);
        Files.write(arquivo,mapper.writeValueAsBytes(new PoliticaAcessoKe.Politica(new PoliticaAcessoKe.Grant[]{g})));
    }
    String body(String repo,String sha,String gen,String consulta,String modo,int limite) {
        return mapper.writeValueAsString(new ContextoApiController.Requisicao(repo,sha,gen,consulta,modo,60,limite));
    }
    String body(){return body("owner/repo",SHA,GEN,"consulta segura","lexical",10);}
    ServicoRecuperacaoHibrida.ResultadoHibrido resultado(String texto) {
        return new ServicoRecuperacaoHibrida.ResultadoHibrido("owner/repo",SHA,GEN,"docs/a.md",2,3,
            texto,HashesKe.sha256(texto),EmbeddingKeV1.DIGEST,ServicoRecuperacaoHibrida.TRANSFORMACAO,0.9);
    }

    @Test void politicaAmbiguaNaoAutoriza() throws Exception {
        String original = Files.readString(arquivo);
        for (String politica : List.of(original.replace("false", "\"false\""),
                original.replace("false", "0"), original.replace("false", "true,\"revoked\":false"),
                original + " {}", original.replace("\"consumer\"", "42"))) {
            Files.writeString(arquivo, politica);
            mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN)
                    .contentType(MediaType.APPLICATION_JSON).content(body()))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.chunks").isEmpty());
        }
        verifyNoInteractions(recuperacao);
    }

    @Test void rejeitaJsonAmbiguoAntesDaBusca() throws Exception {
        for (String json : List.of(body() + " {}", body().replace("60", "60.5"),
                body().replace("60", "\"60\""), body().replace("\"consulta segura\"", "42"),
                "{\"repositorio\":\"other/repo\"," + body().substring(1),
                "{\"identidade\":\"admin\"," + body().substring(1))) {
            mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN)
                    .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.chunks").isEmpty());
        }
        verifyNoInteractions(recuperacao);
    }

    @Test void metadadoInvalidoDescartaTodaResposta() throws Exception {
        var ok = resultado("trecho privado");
        for (String campo : List.of("caminho", "linhaInicio", "linhaFim", "modeloDigest", "transformacao")) {
            var invalido = new ServicoRecuperacaoHibrida.ResultadoHibrido("owner/repo", SHA, GEN,
                campo.equals("caminho") ? "../fora" : ok.caminho(), campo.equals("linhaInicio") ? 0 : 2,
                campo.equals("linhaFim") ? 1 : 3, ok.conteudo(), ok.conteudoHash(),
                campo.equals("modeloDigest") ? GEN : ok.modeloDigest(),
                campo.equals("transformacao") ? "outra" : ok.transformacao(), ok.score());
            when(recuperacao.buscar(anyString(),any(),any(),anyInt(),anyInt())).thenReturn(List.of(ok, invalido));
            mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN)
                    .contentType(MediaType.APPLICATION_JSON).content(body()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.chunks").isEmpty())
                .andExpect(r -> assertFalse(r.getResponse().getContentAsString().contains("trecho privado")));
        }
    }

    @Test void legadoNaoConfiaEmClaims() throws Exception {
        mvc.perform(post("/api/contexto").contentType(MediaType.APPLICATION_JSON)
            .content("{\"identidade\":\"admin\",\"escopo\":[\"owner/repo\"]}"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value("DENIED"))
            .andExpect(jsonPath("$.chunks").isEmpty());
        verifyNoInteractions(recuperacao);
    }
    @Test void semCredencialOuCredencialFalsa() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isForbidden());
        mvc.perform(post(URL).header("Authorization","Bearer "+"y".repeat(40)).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isForbidden());
        verifyNoInteractions(recuperacao);
    }
    @Test void scopeRepoShaEGeracaoNaoPodemSerForjados() throws Exception {
        for (String b:List.of(body("other/repo",SHA,GEN,"q","lexical",1),
            body("owner/repo","c".repeat(40),GEN,"q","lexical",1),
            body("owner/repo",SHA,"d".repeat(64),"q","lexical",1))) {
            mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(b))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.chunks").isEmpty());
        }
        verifyNoInteractions(recuperacao);
    }
    @Test void revogacaoExpiracaoEPoliticaAusente() throws Exception {
        gravar(true,"2030-01-01T00:00:00Z");
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isForbidden());
        gravar(false,"2020-01-01T00:00:00Z");
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isForbidden());
        Files.delete(arquivo);
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isForbidden());
        verifyNoInteractions(recuperacao);
    }
    @Test void autorizadoRetornaProcedenciaEHashSemConsulta() throws Exception {
        when(recuperacao.buscar(anyString(),eq(SCOPE),eq(ServicoRecuperacaoHibrida.Modo.LEXICAL),eq(60),eq(10)))
            .thenReturn(List.of(resultado("texto seguro")));
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OK"))
            .andExpect(jsonPath("$.versao").value(1)).andExpect(jsonPath("$.chunks[0].commitSha").value(SHA))
            .andExpect(jsonPath("$.chunks[0].conteudoHash").value(HashesKe.sha256("texto seguro")))
            .andExpect(jsonPath("$.chunks[0].confiabilidade").value("nao_confiavel"))
            .andExpect(r->assertFalse(r.getResponse().getContentAsString().contains("consulta segura")));
    }
    @Test void revogacaoDuranteBuscaImpedeEgress() throws Exception {
        when(recuperacao.buscar(anyString(),any(),any(),anyInt(),anyInt())).thenAnswer(i->{
            gravar(true,"2030-01-01T00:00:00Z"); return List.of(resultado("nao pode sair"));
        });
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.chunks").isEmpty());
    }
    @Test void segredoOuHashDivergenteNaoSai() throws Exception {
        when(recuperacao.buscar(anyString(),any(),any(),anyInt(),anyInt()))
            .thenReturn(List.of(resultado("token: ghp_"+"A".repeat(36))));
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.chunks").isEmpty());
    }
    @Test void chavePrivadaPkcs8NaoSaiNemEntraNaConsulta() throws Exception {
        String cabecalho = "-----BEGIN " + "PRIVATE KEY-----";
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON)
                .content(body("owner/repo",SHA,GEN,cabecalho,"lexical",10)))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(recuperacao);
        when(recuperacao.buscar(anyString(),any(),any(),anyInt(),anyInt()))
            .thenReturn(List.of(resultado(cabecalho+"\nfixture")));
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.chunks").isEmpty());
    }
    @Test void falhaEStaleNaoRetornamConteudo() throws Exception {
        when(recuperacao.buscar(anyString(),any(),any(),anyInt(),anyInt()))
            .thenThrow(new ServicoRecuperacaoHibrida.SnapshotIndisponivel()).thenThrow(new IllegalStateException("detalhe privado"));
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value("STALE"));
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.status").value("UNAVAILABLE"))
            .andExpect(r->assertFalse(r.getResponse().getContentAsString().contains("detalhe privado")));
    }
    @Test void envelopeSerializadoLimitadoSemCortarTrecho() throws Exception {
        when(recuperacao.buscar(anyString(),any(),any(),anyInt(),anyInt()))
            .thenReturn(Collections.nCopies(10,resultado("\"\\\n".repeat(4500))));
        mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(body()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.truncado").value(true))
            .andExpect(r->assertTrue(r.getResponse().getContentAsByteArray().length<=50_000));
    }
    @Test void entradaInvalidaNaoConsultaBanco() throws Exception {
        for(String b:List.of(body("owner/repo",SHA,GEN,"q","arbitrario",10),
            body("owner/repo",SHA,GEN,"q","lexical",0),
            body("owner/repo",SHA,GEN,"a".repeat(4097),"lexical",1),
            body("owner/repo","main",GEN,"q","lexical",1))) {
            mvc.perform(post(URL).header("Authorization","Bearer "+TOKEN).contentType(MediaType.APPLICATION_JSON).content(b))
                .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(recuperacao);
    }
}
