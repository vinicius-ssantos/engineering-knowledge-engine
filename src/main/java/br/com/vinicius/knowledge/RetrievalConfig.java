package br.com.vinicius.knowledge;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Ativação explícita; não expõe API nem inicia ingestão. */
@Configuration(proxyBeanMethods = false)
@Profile("recuperacao-experimental")
class RetrievalConfig {
    @Bean
    ExperimentalRetrieval experimentalRetrieval(EmbeddingProbe embeddingProbe) {
        return new ExperimentalRetrieval(embeddingProbe::generate);
    }
}
