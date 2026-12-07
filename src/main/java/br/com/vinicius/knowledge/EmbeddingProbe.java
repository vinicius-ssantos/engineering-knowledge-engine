package br.com.vinicius.knowledge;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.ollama.api.OllamaEmbeddingOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Sonda experimental; não é API de recuperação nem autoridade de acesso. */
@Component
class EmbeddingProbe {

    private static final OllamaEmbeddingOptions EMBEDDING_OPTIONS = OllamaEmbeddingOptions.builder()
            .model("qwen3-embedding:0.6b")
            .numCtx(2048)
            .truncate(false)
            .keepAlive("30s")
            .build();

    private final EmbeddingModel model;
    private final MeterRegistry meterRegistry;

    EmbeddingProbe(EmbeddingModel model, @Autowired(required = false) MeterRegistry meterRegistry) {
        this.model = model;
        this.meterRegistry = meterRegistry;
    }

    float[] generate(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Texto vazio");
        }
        if (meterRegistry != null) {
            return Timer.builder("ke.embedding.latency")
                .register(meterRegistry)
                .record(() -> model.call(new EmbeddingRequest(List.of(text), EMBEDDING_OPTIONS)).getResult().getOutput());
        }
        return model.call(new EmbeddingRequest(List.of(text), EMBEDDING_OPTIONS)).getResult().getOutput();
    }
}
