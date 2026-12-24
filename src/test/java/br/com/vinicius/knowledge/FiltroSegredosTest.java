package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FiltroSegredosTest {

    @Test
    void textoLimpoNaoAltera() {
        var r = FiltroSegredos.aplicar("documentação sem segredos");
        assertEquals("documentação sem segredos", r.texto());
        assertEquals(0, r.substituicoes());
    }

    @Test
    void removePkeyPrivada() {
        var r = FiltroSegredos.aplicar("valor: -----BEGIN RSA PRIVATE KEY-----");
        assertFalse(r.texto().contains("BEGIN RSA PRIVATE KEY"));
        assertTrue(r.texto().contains(FiltroSegredos.PLACEHOLDER));
        assertEquals(1, r.substituicoes());
    }

    @Test
    void removeGhpToken() {
        String token = "ghp_" + "A".repeat(36);
        var r = FiltroSegredos.aplicar("token: " + token);
        assertFalse(r.texto().contains(token));
        assertTrue(r.texto().contains(FiltroSegredos.PLACEHOLDER));
        assertEquals(1, r.substituicoes());
    }

    @Test
    void removeSkToken() {
        String token = "sk-" + "B".repeat(48);
        var r = FiltroSegredos.aplicar("chave: " + token);
        assertFalse(r.texto().contains(token));
        assertEquals(1, r.substituicoes());
    }

    @Test
    void removeApiKey() {
        var r = FiltroSegredos.aplicar("api_key: minhaChaveSecreta1234567890");
        assertTrue(r.texto().contains(FiltroSegredos.PLACEHOLDER));
        assertTrue(r.substituicoes() >= 1);
    }

    @Test
    void removePassword() {
        var r = FiltroSegredos.aplicar("password: Senha@Secreta123");
        assertTrue(r.texto().contains(FiltroSegredos.PLACEHOLDER));
        assertTrue(r.substituicoes() >= 1);
    }

    @Test
    void removeBearerToken() {
        var r = FiltroSegredos.aplicar("Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.payload");
        assertTrue(r.texto().contains(FiltroSegredos.PLACEHOLDER));
        assertTrue(r.substituicoes() >= 1);
    }

    @Test
    void temSegredoDetecta() {
        assertTrue(FiltroSegredos.temSegredo("ghp_" + "X".repeat(36)));
        assertFalse(FiltroSegredos.temSegredo("texto inofensivo sem nada sensível"));
    }

    @Test
    void contaMultiplasSubstituicoes() {
        String ghp = "ghp_" + "A".repeat(36);
        String ghs = "ghs_" + "B".repeat(36);
        var r = FiltroSegredos.aplicar(ghp + " e " + ghs);
        assertEquals(2, r.substituicoes());
    }

    // Fixtures montadas em partes: sintéticas, sem credencial real nem literal reconhecível no código-fonte.
    @Test
    void detectaFormatosAtuaisDeCredencial() {
        String pem = "-----BEGIN ", chave = "PRIVATE KEY";
        for (String segredo : List.of(
                pem + chave + "-----",
                pem + "ENCRYPTED " + chave + "-----",
                pem + "PGP " + chave + " BLOCK-----",
                "github_" + "pat_" + "A".repeat(22) + "_" + "B".repeat(59),
                "gho" + "_" + "C".repeat(36),
                "ghu" + "_" + "D".repeat(36),
                "AKIA" + "E".repeat(16),
                "ASIA" + "F".repeat(16),
                "sk-" + "proj-" + "G".repeat(48),
                "sk-" + "ant-api03-" + "H".repeat(48)))
            assertTrue(FiltroSegredos.temSegredo("antes " + segredo + " depois"), segredo);
    }

    @Test
    void citacaoDePrefixoOuChavePublicaPermaneceElegivel() {
        for (String texto : List.of(
                "-----BEGIN PUBLIC KEY-----",
                "-----BEGIN CERTIFICATE-----",
                "tokens github_pat_, gho_ e sk-ant- não podem ser versionados",
                "a PRIVATE KEY fica fora do repositório",
                "task-project-planning-and-estimation-guidelines",
                "task-proj-planning-and-estimation-guidelines"))
            assertFalse(FiltroSegredos.temSegredo(texto), texto);
    }

    @Test
    void entradaRepetitivaNaoEstouraPilha() {
        for (int repeticoes : new int[] {2030, 32_000})
            assertFalse(FiltroSegredos.temSegredo("-----BEGIN " + "A ".repeat(repeticoes)));
    }
}
