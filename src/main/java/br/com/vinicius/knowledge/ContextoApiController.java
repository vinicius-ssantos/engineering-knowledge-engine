package br.com.vinicius.knowledge;

import java.util.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

/** API interna v1. Identidade/escopo são verificados no servidor, não no JSON. */
@RestController
@Profile("contexto-api & !ingestao-corpus")
class ContextoApiController {
    private static final Logger log = LoggerFactory.getLogger(ContextoApiController.class);
    private static final int MAX_EGRESS = 50_000, MAX_BODY = 16_384;
    private final ServicoRecuperacaoHibrida recuperacao;
    private final PoliticaAcessoKe politica;
    private final ObjectMapper mapper;

    ContextoApiController(ServicoRecuperacaoHibrida recuperacao, PoliticaAcessoKe politica, ObjectMapper mapper) {
        this.recuperacao = recuperacao;
        this.politica = politica;
        this.mapper = mapper;
    }

    record Requisicao(String repositorio, String commitSha, String geracao, String consulta,
                     String modo, Integer kRrf, Integer limite) {}
    record Chunk(String repositorio, String commitSha, String geracao, String caminho,
                 int linhaInicio, int linhaFim, String conteudo, String conteudoHash,
                 String modeloDigest, String transformacao, double score, String confiabilidade) {}
    record Resposta(int versao, String correlacao, String status, String repositorio,
                    String commitSha, String geracao, String modo, String modeloDigest,
                    String consultaHash, List<Chunk> chunks, int totalResultados, boolean truncado) {}

    @PostMapping(path="/api/contexto", produces="application/json")
    ResponseEntity<byte[]> legado() {
        // Contrato histórico confiava em identidade/escopo do solicitante. Não manter rota de bypass.
        return erro(403, "DENIED", UUID.randomUUID().toString());
    }

    @PostMapping(path="/api/v1/contexto", consumes="application/json", produces="application/json")
    ResponseEntity<byte[]> consultar(HttpServletRequest http,
                       @RequestHeader(value="Authorization", required=false) String authorization) {
        String id = UUID.randomUUID().toString();
        if (authorization == null || !authorization.matches("Bearer [A-Za-z0-9._~-]{32,256}"))
            return erro(403,"DENIED",id);
        EscopoKe escopo;
        Requisicao req;
        ServicoRecuperacaoHibrida.Modo modo;
        int k, limite;
        try {
            byte[] bytes = http.getInputStream().readNBytes(MAX_BODY + 1);
            if (bytes.length > MAX_BODY) return erro(400,"INVALID_REQUEST",id);
            req = EntradaJsonKe.ler(bytes, Requisicao.class);
            escopo = new EscopoKe(req.repositorio(), req.commitSha(), req.geracao());
            modo = switch (req.modo()) {
                case "lexical" -> ServicoRecuperacaoHibrida.Modo.LEXICAL;
                case "vetorial" -> ServicoRecuperacaoHibrida.Modo.VETORIAL;
                case "hibrida" -> ServicoRecuperacaoHibrida.Modo.HIBRIDA;
                default -> throw new IllegalArgumentException("modo invalido");
            };
            k = req.kRrf() == null ? 60 : req.kRrf();
            limite = req.limite() == null ? 10 : req.limite();
            ServicoRecuperacaoHibrida.validarConsulta(req.consulta(), modo, k, limite);
            if (FiltroSegredos.temSegredo(req.consulta())) return erro(400,"INVALID_REQUEST",id);
        } catch (Exception e) { return erro(400,"INVALID_REQUEST",id); }

        var identidade = politica.autorizar(authorization, escopo);
        if (identidade.isEmpty()) return erro(403,"DENIED",id);
        try {
            var encontrados = recuperacao.buscar(req.consulta(), escopo, modo, k, limite);
            List<Chunk> chunks = new ArrayList<>();
            boolean truncado = false;
            String consultaHash = HashesKe.sha256(req.consulta());
            for (var r : encontrados) {
                try {
                    EscopoKe.validarCaminho(r.caminho());
                } catch (IllegalArgumentException invalido) {
                    return erro(409,"STALE",id);
                }
                if (r.linhaInicio() < 1 || r.linhaFim() < r.linhaInicio() ||
                    !EmbeddingKeV1.DIGEST.equals(r.modeloDigest()) ||
                    !ServicoRecuperacaoHibrida.TRANSFORMACAO.equals(r.transformacao()) ||
                    !escopo.repositorio().equals(r.repositorio()) || !escopo.commitSha().equals(r.commitSha()) ||
                    !escopo.geracao().equals(r.geracao()) || !HashesKe.sha256(r.conteudo()).equals(r.conteudoHash()) ||
                    FiltroSegredos.temSegredo(r.conteudo()) || !Double.isFinite(r.score()))
                    return erro(409,"STALE",id);
                chunks.add(new Chunk(r.repositorio(), r.commitSha(), r.geracao(), r.caminho(),
                    r.linhaInicio(),r.linhaFim(),r.conteudo(),r.conteudoHash(),r.modeloDigest(),
                    r.transformacao(),r.score(),"nao_confiavel"));
                // Medir o envelope final serializado, inclusive metadados e escapes.
                if (serializar(resposta(id,escopo,modo,consultaHash,chunks,true)).length > MAX_EGRESS) {
                    chunks.removeLast();
                    truncado = true;
                    break;
                }
            }
            Resposta resposta = resposta(id,escopo,modo,consultaHash,chunks,truncado);
            byte[] bytes = serializar(resposta);
            if (bytes.length > MAX_EGRESS) return erro(503,"UNAVAILABLE",id);
            // Ponto de decisão de saída: revogação/expiração reavaliadas, sem fallback.
            if (!politica.autorizar(authorization, escopo).equals(identidade))
                return erro(403,"DENIED",id);
            log.info("ke_v1 correlacao={} identidadeHash={} escopoHash={} status={} resultados={}",
                id, HashesKe.sha256(identidade.get().valor()),
                HashesKe.sha256(escopo.repositorio()+"/"+escopo.commitSha()+"/"+escopo.geracao()),
                resposta.status(), chunks.size());
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_JSON).body(bytes);
        } catch (ServicoRecuperacaoHibrida.SnapshotIndisponivel e) {
            return erro(409,"STALE",id);
        } catch (Exception e) {
            return erro(503,"UNAVAILABLE",id);
        }
    }

    private Resposta resposta(String id, EscopoKe e, ServicoRecuperacaoHibrida.Modo modo, String hash,
                              List<Chunk> chunks, boolean truncado) {
        return new Resposta(1,id,chunks.isEmpty() ? "INSUFFICIENT_EVIDENCE" : "OK",
            e.repositorio(),e.commitSha(),e.geracao(),modo.name().toLowerCase(Locale.ROOT),
            EmbeddingKeV1.DIGEST,hash,List.copyOf(chunks),chunks.size(),truncado);
    }

    private byte[] serializar(Resposta resposta) {
        return mapper.writeValueAsBytes(resposta);
    }

    private ResponseEntity<byte[]> erro(int http, String status, String id) {
        log.info("ke_v1 correlacao={} status={}",id,status);
        var r = new Resposta(1,id,status,null,null,null,null,null,null,List.of(),0,false);
        return ResponseEntity.status(http).cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_JSON).body(serializar(r));
    }
}
