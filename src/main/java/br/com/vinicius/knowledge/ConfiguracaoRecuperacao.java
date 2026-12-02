package br.com.vinicius.knowledge;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Ativação explícita; não expõe API nem inicia ingestão. */
@Configuration(proxyBeanMethods = false)
@Profile("recuperacao-experimental")
class ConfiguracaoRecuperacao {
    @Bean
    RecuperacaoExperimental recuperacaoExperimental(SondaEmbedding sonda) {
        return new RecuperacaoExperimental(sonda::gerar);
    }
}
