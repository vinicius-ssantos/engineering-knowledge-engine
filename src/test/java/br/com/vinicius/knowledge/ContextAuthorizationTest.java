package br.com.vinicius.knowledge;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContextAuthorizationTest {
    @Test
    void configuracaoAusenteNegaMesmoComTokenERepositorio() {
        var policy = new ContextAuthorization("", "", "repo1", "repo1");
        assertFalse(policy.allows("token", "repo1"));
    }

    @Test
    void politicaRestringeTokenERepositorio() {
        var policy = new ContextAuthorization("token-secreto", "principal", "repo1", "repo2");
        assertTrue(policy.allows("token-secreto", "repo1"));
        assertFalse(policy.allows("outro", "repo1"));
        assertFalse(policy.allows("token-secreto", "repo2"));
        assertFalse(policy.isNormative("repo1"));
    }
}
