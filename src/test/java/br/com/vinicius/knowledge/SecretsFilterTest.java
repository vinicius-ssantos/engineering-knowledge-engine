package br.com.vinicius.knowledge;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SecretsFilterTest {

    @Test
    void textoLimpoNaoAltera() {
        var r = SecretsFilter.apply("documentação sem segredos");
        assertEquals("documentação sem segredos", r.text());
        assertEquals(0, r.substitutions());
    }

    @Test
    void removePkeyPrivada() {
        var r = SecretsFilter.apply("valor: -----BEGIN RSA PRIVATE KEY-----");
        assertFalse(r.text().contains("BEGIN RSA PRIVATE KEY"));
        assertTrue(r.text().contains(SecretsFilter.PLACEHOLDER));
        assertEquals(1, r.substitutions());
    }

    @Test
    void removeGhpToken() {
        String token = "ghp_" + "A".repeat(36);
        var r = SecretsFilter.apply("token: " + token);
        assertFalse(r.text().contains(token));
        assertTrue(r.text().contains(SecretsFilter.PLACEHOLDER));
        assertEquals(1, r.substitutions());
    }

    @Test
    void removeSkToken() {
        String token = "sk-" + "B".repeat(48);
        var r = SecretsFilter.apply("chave: " + token);
        assertFalse(r.text().contains(token));
        assertEquals(1, r.substitutions());
    }

    @Test
    void removeApiKey() {
        var r = SecretsFilter.apply("api_key: minhaChaveSecreta1234567890");
        assertTrue(r.text().contains(SecretsFilter.PLACEHOLDER));
        assertTrue(r.substitutions() >= 1);
    }

    @Test
    void removePassword() {
        var r = SecretsFilter.apply("password: Senha@Secreta123");
        assertTrue(r.text().contains(SecretsFilter.PLACEHOLDER));
        assertTrue(r.substitutions() >= 1);
    }

    @Test
    void removeBearerToken() {
        var r = SecretsFilter.apply("Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.payload");
        assertTrue(r.text().contains(SecretsFilter.PLACEHOLDER));
        assertTrue(r.substitutions() >= 1);
    }

    @Test
    void temSegredoDetecta() {
        assertTrue(SecretsFilter.hasSecret("ghp_" + "X".repeat(36)));
        assertFalse(SecretsFilter.hasSecret("texto inofensivo sem nada sensível"));
    }

    @Test
    void contaMultiplasSubstituicoes() {
        String ghp = "ghp_" + "A".repeat(36);
        String ghs = "ghs_" + "B".repeat(36);
        var r = SecretsFilter.apply(ghp + " e " + ghs);
        assertEquals(2, r.substitutions());
    }
}
