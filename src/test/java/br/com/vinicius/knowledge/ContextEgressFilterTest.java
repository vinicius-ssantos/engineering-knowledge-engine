package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.junit.jupiter.api.Assertions.*;

class ContextEgressFilterTest {
    @Test
    void rejeitaRespostaSerializadaMaiorQueLimite() throws Exception {
        var filter = new ContextEgressFilter(12);
        var request = new MockHttpServletRequest("POST", "/api/contexto");
        request.setServletPath("/api/contexto");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) ->
            res.getOutputStream().write("{\"x\":\"áááá\"}".getBytes(StandardCharsets.UTF_8)));
        assertEquals(413, response.getStatus());
        assertEquals(0, response.getContentAsByteArray().length);
    }

    @Test
    void preservaRespostaQueCabe() throws Exception {
        var filter = new ContextEgressFilter(20);
        var request = new MockHttpServletRequest("POST", "/api/contexto");
        request.setServletPath("/api/contexto");
        var response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> res.getOutputStream().write("{}".getBytes(StandardCharsets.UTF_8)));
        assertEquals(200, response.getStatus());
        assertEquals("{}", response.getContentAsString());
    }
}
