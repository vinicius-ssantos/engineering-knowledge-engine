package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
class ContextoApiController {

    private static final Logger log = LoggerFactory.getLogger(ContextoApiController.class);
    private static final int MAX_RESULTADO = 10;
    private static final int MAX_BYTES_EGRESS = 50_000;

    private final ServicoRecuperacaoHibrida recuperacao;

    ContextoApiController(ServicoRecuperacaoHibrida recuperacao) {
        this.recuperacao = recuperacao;
    }

    record RequisicaoContexto(
        String identidade,
        List<String> escopo,
        String consulta,
        String repositorio,
        String modo,
        Integer kRrf,
        Integer limite,
        List<String> reposNormativos
    ) {}

    record ChunkContexto(
        String repositorio, String caminho, String conteudo,
        String confiabilidade, String commitSha, int linhaInicio, int linhaFim
    ) {}

    record RespostaContexto(
        boolean autorizado, String identidade, String repositorio, String modo,
        String consultaHash, String timestampIso,
        List<ChunkContexto> chunks, int totalResultados,
        int segredosRemovidos, boolean truncadoPorEgress, String erro
    ) {}

    @PostMapping(consumes = "application/json", produces = "application/json")
    ResponseEntity<RespostaContexto> consultar(@RequestBody RequisicaoContexto req) {
        String timestampIso = Instant.now().toString();
        String consultaHash = sha256(req.consulta() != null ? req.consulta() : "");
        List<String> escopo = req.escopo() != null ? req.escopo() : List.of();
        List<String> normativos = req.reposNormativos() != null ? req.reposNormativos() : List.of();

        if (!autorizado(req.identidade(), escopo, req.repositorio())) {
            auditar(req.identidade(), escopo, req.repositorio(), consultaHash, 0, timestampIso, false);
            return ResponseEntity.status(403).body(new RespostaContexto(
                false, req.identidade(), req.repositorio(), modoOuPadrao(req.modo()),
                consultaHash, timestampIso, List.of(), 0, 0, false, "autorização negada"
            ));
        }

        try {
            int limite = req.limite() != null ? Math.min(req.limite(), MAX_RESULTADO) : MAX_RESULTADO;
            int kRrf = req.kRrf() != null ? req.kRrf() : ServicoRecuperacaoHibrida.K_RRF_PADRAO;
            ServicoRecuperacaoHibrida.Modo modo = parseModo(req.modo());

            var brutos = recuperacao.buscar(req.consulta(), req.repositorio(), modo, kRrf, limite);

            int segredosTotal = 0;
            List<ChunkContexto> chunks = new ArrayList<>();
            for (var r : brutos) {
                var filtrado = FiltroSegredos.aplicar(r.conteudo());
                segredosTotal += filtrado.substituicoes();
                String confiabilidade = normativos.contains(r.repositorio()) ? "normativo" : "nao_confiavel";
                chunks.add(new ChunkContexto(
                    r.repositorio(), r.caminho(), filtrado.texto(),
                    confiabilidade, r.commitSha(), r.linhaInicio(), r.linhaFim()
                ));
            }

            var limitados = limitarEgress(chunks);
            auditar(req.identidade(), escopo, req.repositorio(), consultaHash, limitados.chunks().size(), timestampIso, true);

            return ResponseEntity.ok(new RespostaContexto(
                true, req.identidade(), req.repositorio(), modoOuPadrao(req.modo()),
                consultaHash, timestampIso,
                limitados.chunks(), limitados.chunks().size(),
                segredosTotal, limitados.truncado(), null
            ));
        } catch (Exception e) {
            log.error("Erro na recuperação: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(new RespostaContexto(
                false, req.identidade(), req.repositorio(), modoOuPadrao(req.modo()),
                consultaHash, timestampIso, List.of(), 0, 0, false, "erro interno"
            ));
        }
    }

    private static boolean autorizado(String identidade, List<String> escopo, String repositorio) {
        if (identidade == null || identidade.isBlank()) return false;
        if (escopo == null || escopo.isEmpty()) return false;
        return repositorio != null && escopo.contains(repositorio);
    }

    private static ServicoRecuperacaoHibrida.Modo parseModo(String s) {
        if (s == null) return ServicoRecuperacaoHibrida.Modo.HIBRIDA;
        return switch (s.toLowerCase()) {
            case "lexical"  -> ServicoRecuperacaoHibrida.Modo.LEXICAL;
            case "vetorial" -> ServicoRecuperacaoHibrida.Modo.VETORIAL;
            default         -> ServicoRecuperacaoHibrida.Modo.HIBRIDA;
        };
    }

    private static String modoOuPadrao(String s) {
        return s != null ? s : "hibrida";
    }

    private record EgressResult(List<ChunkContexto> chunks, boolean truncado) {}

    private static EgressResult limitarEgress(List<ChunkContexto> chunks) {
        int total = 0;
        List<ChunkContexto> resultado = new ArrayList<>();
        for (var c : chunks) {
            int tam = c.conteudo().getBytes(StandardCharsets.UTF_8).length;
            if (total + tam > MAX_BYTES_EGRESS) return new EgressResult(resultado, true);
            resultado.add(c);
            total += tam;
        }
        return new EgressResult(resultado, false);
    }

    private static String sha256(String texto) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            return "unavailable";
        }
    }

    private void auditar(String identidade, List<String> escopo, String repositorio,
                         String consultaHash, int totalResultados, String timestamp, boolean autorizado) {
        log.info("auditoria identidade={} escopo={} repositorio={} consultaHash={} resultados={} autorizado={}",
            identidade, escopo, repositorio, consultaHash, totalResultados, autorizado);
    }
}
