package br.com.vinicius.knowledge;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "ke.auth.token=synthetic-test-token", "ke.auth.identity=principal-test",
    "ke.auth.repositories=repo-permitido", "ke.auth.normative-repositories="
})
@ActiveProfiles({"recuperacao-pgvector", "contexto-api"})
@EnabledIfEnvironmentVariable(named = "KE_DSN", matches = ".+")
class ContextApiSpringIntegrationTest {
    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry properties) {
        var uri = java.net.URI.create(System.getenv("KE_DSN"));
        properties.add("spring.datasource.url", () -> "jdbc:postgresql://" + uri.getHost() + ":" + uri.getPort() + uri.getPath());
        String[] credentials = uri.getUserInfo().split(":", 2);
        properties.add("spring.datasource.username", () -> credentials[0]);
        properties.add("spring.datasource.password", () -> credentials.length > 1 ? credentials[1] : "");
    }

    @Autowired ContextApiController controller;
    @Autowired org.springframework.core.env.Environment environment;
    @org.springframework.boot.test.web.server.LocalServerPort int port;

    @Test
    void politicaSpringNegaTokenAusenteERepoNaoPermitido() {
        assertEquals("127.0.0.1", environment.getProperty("server.address"));
        var request = new ContextApiController.ContextRequest("forjado", java.util.List.of("outro"), "q", "outro", "lexical", null, null, java.util.List.of("outro"));
        assertEquals(403, controller.query(request, null).getStatusCode().value());
        assertEquals(403, controller.query(request, "synthetic-test-token").getStatusCode().value());
    }

    @Test
    void politicaSpringPermiteRepositorioConfigurado() {
        var request = new ContextApiController.ContextRequest("forjado", java.util.List.of(), "q", "repo-permitido", "lexical", null, null, java.util.List.of());
        var response = controller.query(request, "synthetic-test-token");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("principal-test", response.getBody().identity());
    }

    @Test
    void httpNegaCredencialAusenteEAutorizaPoliticaConfigurada() throws Exception {
        var client = java.net.http.HttpClient.newHttpClient();
        var endpoint = java.net.URI.create("http://127.0.0.1:" + port + "/api/contexto");
        String body = "{\"identity\":\"forjado\",\"scope\":[\"outro\"],\"repository\":\"repo-permitido\",\"mode\":\"lexical\",\"query\":\"q\"}";
        var denied = java.net.http.HttpRequest.newBuilder(endpoint).header("Content-Type", "application/json")
            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
        assertEquals(403, client.send(denied, java.net.http.HttpResponse.BodyHandlers.ofString()).statusCode());
        var allowed = java.net.http.HttpRequest.newBuilder(endpoint).header("Content-Type", "application/json")
            .header("X-KE-Token", "synthetic-test-token")
            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
        var response = client.send(allowed, java.net.http.HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("principal-test"));
        assertFalse(response.body().contains("forjado"));
    }

    @Test
    void httpRejeitaRespostaComMetadadosAcimaDoLimite() throws Exception {
        var endpoint = java.net.URI.create("http://127.0.0.1:" + port + "/api/contexto");
        String body = "{\"repository\":\"" + "a".repeat(60000) + "\",\"query\":\"q\"}";
        var request = java.net.http.HttpRequest.newBuilder(endpoint).header("Content-Type", "application/json")
            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
        var response = java.net.http.HttpClient.newHttpClient().send(request, java.net.http.HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(413, response.statusCode());
        assertEquals(0, response.body().length);
    }
}
