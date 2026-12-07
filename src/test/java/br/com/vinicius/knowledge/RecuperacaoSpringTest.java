package br.com.vinicius.knowledge;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("recuperacao-experimental")
class RecuperacaoSpringTest {
    private static final AtomicInteger chamadas = new AtomicInteger();
    private static final HttpServer servidor = iniciar();
    private static HttpServer iniciar() {
        try {
            var s = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
            s.createContext("/api/embed", e -> {
                try(e) {
                    chamadas.incrementAndGet();
                    var corpo = new String(e.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
                    String vetor = corpo.contains("java") ? "1,0" : "0,1";
                    var resposta = ("{\"model\":\"qwen3-embedding:0.6b\",\"embeddings\":[["+vetor+",0".repeat(1022)+"]]}").getBytes(StandardCharsets.UTF_8);
                    e.getResponseHeaders().set("Content-Type","application/json");
                    e.sendResponseHeaders(200,resposta.length);
                    e.getResponseBody().write(resposta);
                }
            });
            s.start(); return s;
        } catch(java.io.IOException e) { throw new IllegalStateException(e); }
    }
    @DynamicPropertySource static void endpoint(DynamicPropertyRegistry r) {
        r.add("spring.ai.ollama.base-url",()->"http://127.0.0.1:"+servidor.getAddress().getPort());
    }
    @AfterAll static void fechar(){servidor.stop(0);}
    @Autowired ExperimentalRetrieval motor;
    @Test void recuperaViaSpringAiSemEnviarFonteNaoAutorizada() {
        var a = new ExperimentalRetrieval.Source("a","a".repeat(40),"docs/a.md",1,1);
        var b = new ExperimentalRetrieval.Source("b","b".repeat(40),"docs/b.md",1,1);
        int antes=chamadas.get();
        assertThrows(SecurityException.class,()->motor.index(new ExperimentalRetrieval.Passage(b,"python"),Set.of("a")));
        assertEquals(antes,chamadas.get());
        motor.index(new ExperimentalRetrieval.Passage(a,"java"),Set.of("a"));
        motor.index(new ExperimentalRetrieval.Passage(b,"python"),Set.of("b"));
        assertEquals(a,motor.search("java",Set.of("a","b"),2).getFirst().source());
        assertEquals(b,motor.search("java",Set.of("b"),2).getFirst().source());
        assertEquals(antes+4,chamadas.get());
    }
}
