package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * API de contexto KE-M3 em Java; equivalente a consultar() em recuperar_m3_api.py.
 * Requer perfis recuperacao-pgvector e contexto-api ativos.
 * Auditoria: grava hash da consulta via SLF4J (nunca o texto completo).
 */
@RestController
@RequestMapping("/api/contexto")
@Profile("contexto-api")
class ContextApiController {

    private static final Logger log = LoggerFactory.getLogger(ContextApiController.class);

    @Value("${ke.api.max-results:10}")
    private int maxResults;

    @Value("${ke.api.max-bytes-egress:50000}")
    private int maxBytesEgress;

    private final HybridRetrievalService retrieval;
    private final ContextAuthorization authorization;

    ContextApiController(HybridRetrievalService retrieval, ContextAuthorization authorization) {
        this.retrieval = retrieval;
        this.authorization = authorization;
    }

    record ContextRequest(
        String identity,
        List<String> scope,
        String query,
        String repository,
        String mode,
        Integer kRrf,
        Integer limit,
        List<String> normativeRepos
    ) {}

    record ContextChunk(
        String repository, String path, String content,
        String reliability, String commitSha, int startLine, int endLine
    ) {}

    record ContextResponse(
        boolean authorized, String identity, String repository, String mode,
        String queryHash, String timestamp,
        List<ContextChunk> chunks, int totalResults,
        int secretsRemoved, boolean truncatedByEgress, String error
    ) {}

    @PostMapping(consumes = "application/json", produces = "application/json")
    ResponseEntity<ContextResponse> query(
            @RequestBody ContextRequest req,
            @RequestHeader(value = "X-KE-Token", required = false) String keToken) {
        String timestamp = Instant.now().toString();
        String queryHash = sha256(req.query() != null ? req.query() : "");
        List<String> scope = List.copyOf(authorization.repositories());
        String identity = authorization.identity();
        if (!authorization.allows(keToken, req.repository())) {
            audit(identity, scope, req.repository(), queryHash, 0, timestamp, false);
            return ResponseEntity.status(403).body(new ContextResponse(
                false, identity, req.repository(), modeOrDefault(req.mode()),
                queryHash, timestamp, List.of(), 0, 0, false, "autorização negada"
            ));
        }

        if (req.kRrf() != null && req.kRrf() < 0) {
            audit(identity, scope, req.repository(), queryHash, 0, timestamp, true);
            return ResponseEntity.badRequest().body(new ContextResponse(
                false, identity, req.repository(), modeOrDefault(req.mode()),
                queryHash, timestamp, List.of(), 0, 0, false, "kRrf inválido"
            ));
        }

        try {
            int limit = req.limit() != null ? Math.min(req.limit(), maxResults) : maxResults;
            int kRrf = req.kRrf() != null ? req.kRrf() : HybridRetrievalService.K_RRF_DEFAULT;
            HybridRetrievalService.Mode mode = parseMode(req.mode());

            var raw = retrieval.search(req.query(), req.repository(), mode, kRrf, limit);

            int secretsTotal = 0;
            int injectionBlocked = 0;
            List<ContextChunk> chunks = new ArrayList<>();
            for (var r : raw) {
                if (!req.repository().equals(r.repository())) {
                    log.error("Recuperação retornou repositório fora do escopo autorizado");
                    throw new IllegalStateException("Resultado fora do escopo autorizado");
                }
                var filtered = SecretsFilter.apply(r.content());
                secretsTotal += filtered.substitutions();
                String reliability = authorization.isNormative(r.repository()) ? "normativo" : "nao_confiavel";
                if ("nao_confiavel".equals(reliability)) {
                    var injCheck = InjectionFilter.apply(filtered.text());
                    if (injCheck.blocked()) {
                        injectionBlocked++;
                        log.warn("injection_blocked repositorioHash={} caminhoHash={} queryHash={}",
                            hashNullable(r.repository()), hashNullable(r.path()), queryHash);
                        continue;
                    }
                }
                chunks.add(new ContextChunk(
                    r.repository(), r.path(), filtered.text(),
                    reliability, r.commitSha(), r.startLine(), r.endLine()
                ));
            }

            var limited = limitEgress(chunks);
            audit(identity, scope, req.repository(), queryHash, limited.chunks().size(), timestamp, true);

            return ResponseEntity.ok()
                .header("X-KE-Injection-Blocked", String.valueOf(injectionBlocked))
                .body(new ContextResponse(
                    true, identity, req.repository(), modeOrDefault(req.mode()),
                    queryHash, timestamp,
                    limited.chunks(), limited.chunks().size(),
                    secretsTotal, limited.truncated(), null
                ));
        } catch (Exception e) {
            log.error("Erro na recuperação: tipo={}", e.getClass().getSimpleName());
            return ResponseEntity.internalServerError().body(new ContextResponse(
                false, identity, req.repository(), modeOrDefault(req.mode()),
                queryHash, timestamp, List.of(), 0, 0, false, "erro interno"
            ));
        }
    }

    private static HybridRetrievalService.Mode parseMode(String s) {
        if (s == null) return HybridRetrievalService.Mode.HYBRID;
        return switch (s.toLowerCase()) {
            case "lexical"           -> HybridRetrievalService.Mode.LEXICAL;
            case "vector", "vetorial" -> HybridRetrievalService.Mode.VECTOR;
            default                  -> HybridRetrievalService.Mode.HYBRID;
        };
    }

    private static String modeOrDefault(String s) {
        return s != null ? s : "hybrid";
    }

    private record EgressResult(List<ContextChunk> chunks, boolean truncated) {}

    private EgressResult limitEgress(List<ContextChunk> chunks) {
        int total = 0;
        List<ContextChunk> result = new ArrayList<>();
        for (var c : chunks) {
            int size = c.content().getBytes(StandardCharsets.UTF_8).length;
            if (total + size > maxBytesEgress) return new EgressResult(result, true);
            result.add(c);
            total += size;
        }
        return new EgressResult(result, false);
    }

    private static String sha256(String texto) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            return "unavailable";
        }
    }

    private static String hashNullable(String value) {
        return value == null ? "ausente" : sha256(value);
    }

    private void audit(String identity, List<String> scope, String repository,
                       String queryHash, int totalResults, String timestamp, boolean authorized) {
        log.info("auditoria timestamp={} identidadeHash={} escopoHashes={} repositorioHash={} consultaHash={} resultados={} autorizado={}",
            timestamp, hashNullable(identity), scope.stream().map(ContextApiController::hashNullable).toList(),
            hashNullable(repository), queryHash, totalResults, authorized);
    }
}
