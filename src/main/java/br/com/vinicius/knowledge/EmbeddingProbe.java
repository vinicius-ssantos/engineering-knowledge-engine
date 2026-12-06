package br.com.vinicius.knowledge;

import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.ollama.api.OllamaEmbeddingOptions;
import org.springframework.stereotype.Component;

/** Sonda experimental; não é API de recuperação nem autoridade de acesso. */
@Component
class EmbeddingProbe {
    private final EmbeddingModel model;

    EmbeddingProbe(EmbeddingModel model) {
        this.model = model;
    }

    float[] generate(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Texto vazio");
        }
        var options = OllamaEmbeddingOptions.builder()
                .model("qwen3-embedding:0.6b")
                .numCtx(2048)
                .truncate(false)
                .keepAlive("30s")
                .build();
        return model.call(new EmbeddingRequest(List.of(text), options)).getResult().getOutput();
    }
}
