package br.com.vinicius.knowledge;

import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Integração opt-in KE-M4 em Java; equivalente a integrar() em integrar_m4_optin.py.
 * KE é fonte complementar; GitHub é sempre primário.
 * Fallback silencioso: KE indisponível não afeta o consumidor.
 */
@Service
@Profile("integracao-optin")
class OptinIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(OptinIntegrationService.class);

    record ExternalSource(String path, String content, String reliability, String repository) {}

    record KeQuery(
        String identity, List<String> scope,
        String query, String repository,
        HybridRetrievalService.Mode mode, int kRrf, int limit
    ) {}

    record SourceResult(String path, String content, String reliability, String source, String repository) {}

    private final HybridRetrievalService retrieval;

    OptinIntegrationService(HybridRetrievalService retrieval) {
        this.retrieval = retrieval;
    }

    /**
     * Combina resultados externos com KE (opt-in).
     * Se optin=false ou exceção: retorna apenas fontes externas, sem erro visível.
     */
    List<SourceResult> merge(List<ExternalSource> external, KeQuery ke, boolean optin) {
        Set<String> seen = new LinkedHashSet<>();
        List<SourceResult> result = new ArrayList<>();

        for (var e : external) {
            seen.add(e.path());
            result.add(new SourceResult(e.path(), e.content(), e.reliability(), "externo", e.repository()));
        }

        if (!optin) return result;

        try {
            var chunks = retrieval.search(ke.query(), ke.repository(), ke.mode(), ke.kRrf(), ke.limit());
            for (var c : chunks) {
                if (!seen.contains(c.path())) {
                    seen.add(c.path());
                    var filtered = SecretsFilter.apply(c.content());
                    result.add(new SourceResult(c.path(), filtered.text(), "nao_confiavel", "ke", c.repository()));
                }
            }
        } catch (Exception e) {
            log.debug("KE indisponível, usando apenas fontes externas: {}", e.getMessage());
        }

        return result;
    }
}
