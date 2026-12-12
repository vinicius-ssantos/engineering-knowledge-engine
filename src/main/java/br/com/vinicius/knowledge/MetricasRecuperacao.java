package br.com.vinicius.knowledge;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.function.Supplier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import br.com.vinicius.knowledge.ServicoRecuperacaoHibrida.Modo;

/** Somente dimensões enumeradas. Sem exportação externa por padrão. */
@Component
@Profile("recuperacao-pgvector & contexto-api")
final class MetricasRecuperacao {
    enum Etapa { TOTAL, SNAPSHOT, LEXICAL, EMBEDDING, VETORIAL, FUSAO, REVALIDACAO }
    private final MeterRegistry registry;

    MetricasRecuperacao(MeterRegistry registry) {
        this.registry = registry;
    }

    <T> T medir(Modo modo, Etapa etapa, Supplier<T> operacao) {
        var inicio = Timer.start(registry);
        boolean sucesso = false;
        try {
            T resultado = operacao.get();
            sucesso = true;
            return resultado;
        } finally {
            inicio.stop(registry.timer("ke.recuperacao", "modo", modo.name(),
                "etapa", etapa.name(), "resultado", sucesso ? "OK" : "ERRO"));
        }
    }
}
