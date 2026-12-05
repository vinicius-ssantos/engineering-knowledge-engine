package br.com.vinicius.knowledge;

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
}
