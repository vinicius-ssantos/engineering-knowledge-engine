package br.com.vinicius.knowledge;

import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Liveness sem dados; readiness de um snapshot apenas sob grant válido. */
@RestController
@Profile("contexto-api & !ingestao-corpus")
class SaudeKeController {
    private final PoliticaAcessoKe politica;
    private final ServicoRecuperacaoHibrida recuperacao;
    private final EmbeddingKeV1 embedding;

    SaudeKeController(PoliticaAcessoKe politica, ServicoRecuperacaoHibrida recuperacao,
                      EmbeddingKeV1 embedding) {
        this.politica = politica;
        this.recuperacao = recuperacao;
        this.embedding = embedding;
    }

    @GetMapping("/api/v1/health/live")
    Map<String,String> live() { return Map.of("status","UP"); }

    @GetMapping("/api/v1/health/ready")
    ResponseEntity<Map<String,String>> ready(
        @RequestHeader(value="Authorization",required=false) String authorization,
        @RequestParam String repositorio, @RequestParam String commitSha,
        @RequestParam String geracao) {
        EscopoKe e;
        try { e = new EscopoKe(repositorio,commitSha,geracao); }
        catch (Exception ex) { return resposta(400,"INVALID_REQUEST"); }
        var identidade = politica.autorizar(authorization,e);
        if (identidade.isEmpty()) return resposta(403,"DENIED");
        try {
            recuperacao.verificarSnapshot(e);
            embedding.verificarDigest();
            if (!politica.autorizar(authorization,e).equals(identidade))
                return resposta(403,"DENIED");
            return resposta(200,"READY");
        } catch (Exception ex) {
            return resposta(503,"UNAVAILABLE");
        }
    }

    private ResponseEntity<Map<String,String>> resposta(int code,String status) {
        return ResponseEntity.status(code).cacheControl(CacheControl.noStore()).body(Map.of("status",status));
    }
}
