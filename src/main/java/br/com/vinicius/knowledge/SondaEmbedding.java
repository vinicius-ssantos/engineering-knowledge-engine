package br.com.vinicius.knowledge;

import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.ollama.api.OllamaEmbeddingOptions;
import org.springframework.stereotype.Component;

/** Sonda experimental; não é API de recuperação nem autoridade de acesso. */
@Component
class SondaEmbedding {
    private final EmbeddingModel model;

    SondaEmbedding(EmbeddingModel model) {
        this.model = model;
    }

    float[] gerar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Texto vazio");
        }
        var options = OllamaEmbeddingOptions.builder()
                .model("qwen3-embedding:0.6b")
                .numCtx(2048)
                .truncate(false)
                .keepAlive("30s")
                .build();
        return model.call(new EmbeddingRequest(List.of(texto), options)).getResult().getOutput();
    }
}
