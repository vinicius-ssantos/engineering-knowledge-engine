package br.com.vinicius.knowledge;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Modelo local fixado. A identidade do daemon/armazenamento local é uma precondição do piloto. */
@Component
@Profile("recuperacao-pgvector & (contexto-api | ingestao-corpus)")
class EmbeddingKeV1 implements EmbeddingPort {
    static final String MODELO = "qwen3-embedding:0.6b";
    static final String DIGEST = "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d";
    static final int DIM = 1024;
    private final SondaEmbedding sonda;
    private final ObjectMapper mapper;
    private final URI tags;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
        .followRedirects(HttpClient.Redirect.NEVER).build();

    EmbeddingKeV1(SondaEmbedding sonda, ObjectMapper mapper,
                  @Value("${spring.ai.ollama.base-url:http://127.0.0.1:11434}") String base,
                  @Value("${spring.ai.ollama.embedding.base-url:}") String embeddingBase) {
        this.sonda = sonda;
        this.mapper = mapper;
        // Nenhum fallback externo ou redirecionamento permitido para a v1.
        if (!"http://127.0.0.1:11434".equals(base) ||
            (!embeddingBase.isBlank() && !base.equals(embeddingBase)))
            throw new IllegalArgumentException("KE v1 exige Ollama loopback fixado");
        this.tags = URI.create(base + "/api/tags");
    }

    void verificarDigest() {
        try {
            var req = HttpRequest.newBuilder(tags).timeout(Duration.ofSeconds(3)).GET().build();
            var r = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
            try (var in = r.body()) {
                if (r.statusCode() != 200) throw new IllegalStateException("modelo indisponivel");
                byte[] bytes = in.readNBytes(262145);
                if (bytes.length > 262144) throw new IllegalStateException("catalogo excede limite");
                var models = mapper.readTree(bytes).path("models");
                int matches = 0;
                for (var model : models)
                    if (MODELO.equals(model.path("name").asText()) &&
                        DIGEST.equals(model.path("digest").asText())) matches++;
                if (matches != 1) throw new IllegalStateException("digest nao verificado");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("verificacao interrompida");
        } catch (Exception e) {
            throw new IllegalStateException("modelo local nao verificado");
        }
    }

    @Override
    public float[] gerar(String texto) {
        verificarDigest();
        float[] v = sonda.gerar(texto);
        validar(v);
        verificarDigest();
        return v;
    }

    static void validar(float[] v) {
        if (v == null || v.length != DIM) throw new IllegalArgumentException("dimensao invalida");
        double soma = 0;
        for (float f : v) {
            if (!Float.isFinite(f)) throw new IllegalArgumentException("vetor invalido");
            soma += (double) f * f;
        }
        if (!(soma > 0) || !Double.isFinite(soma)) throw new IllegalArgumentException("vetor nulo");
    }
}
