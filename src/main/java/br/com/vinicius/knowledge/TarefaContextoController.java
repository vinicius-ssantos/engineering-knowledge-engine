package br.com.vinicius.knowledge;

import br.com.vinicius.knowledge.CompiladorContexto.Categoria;
import br.com.vinicius.knowledge.ServicoRecuperacaoHibrida.Modo;
import br.com.vinicius.knowledge.ServicoRecuperacaoHibrida.ResultadoHibrido;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.LongSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

/** prepare_task_context: pacote de evidências por tarefa. Contexto não é ordem de execução. */
@RestController
@Profile("contexto-api & !ingestao-corpus")
@ConditionalOnProperty(name = "ke.v1.tarefa.enabled", havingValue = "true")
class TarefaContextoController {
    private static final Logger log = LoggerFactory.getLogger(TarefaContextoController.class);
    private static final int MAX_BODY = 16_384, MIN_BYTES = 2_048, MAX_BYTES = 50_000;

    private final ServicoRecuperacaoHibrida recuperacao;
    private final PoliticaAcessoKe politica;
    private final ObjectMapper mapper;
    private final LongSupplier nanos;

    @Autowired
    TarefaContextoController(ServicoRecuperacaoHibrida recuperacao, PoliticaAcessoKe politica, ObjectMapper mapper) {
        this(recuperacao, politica, mapper, System::nanoTime);
    }

    TarefaContextoController(ServicoRecuperacaoHibrida recuperacao, PoliticaAcessoKe politica,
                             ObjectMapper mapper, LongSupplier nanos) {
        this.recuperacao = recuperacao;
        this.politica = politica;
        this.mapper = mapper;
        this.nanos = nanos;
    }

    record Requisicao(Integer schemaVersion, String tarefaRef, String tipo, String objetivo, String repositorio,
                      String commitSha, String geracao, String modo, List<String> categoriasObrigatorias,
                      Integer maxBytes, Integer prazoMs) {}
    record Evidencia(String evidenceId, Categoria categoria, String classificacao, String caminho,
                     int linhaInicio, int linhaFim, String conteudoHash, String conteudo, String confiabilidade) {}
    record Cobertura(Categoria categoria, boolean obrigatoria, String status) {}
    record ConsultaExecutada(String consultaHash, String motivo, String modo, String status) {}
    record Orcamento(int maxBytes, String tokenCountMethod, Integer usedTokens, int omitidas) {}
    record Pacote(int schemaVersion, String correlacao, String tarefaRef, String status, String repositorio,
                  String commitSha, String geracao, String estrategia, List<ConsultaExecutada> consultas,
                  List<Evidencia> evidencias, List<Cobertura> cobertura, List<String> lacunas,
                  String contradicoes, Orcamento orcamento) {}

    @PostMapping(path = "/api/v1/tarefa/contexto", consumes = "application/json", produces = "application/json")
    ResponseEntity<byte[]> preparar(HttpServletRequest http,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return compilar(() -> http.getInputStream().readNBytes(MAX_BODY + 1), authorization);
    }

    interface Corpo { byte[] ler() throws java.io.IOException; }

    /** Único caminho de compilação, usado pelo REST e pelo adaptador MCP. */
    ResponseEntity<byte[]> compilar(Corpo corpo, String authorization) {
        long inicio = nanos.getAsLong();
        String id = UUID.randomUUID().toString();
        if (authorization == null || !authorization.matches("Bearer [A-Za-z0-9._~-]{32,256}"))
            return erro(403, "DENIED", id);
        Requisicao req;
        EscopoKe escopo;
        Modo modo;
        CompiladorContexto.Tipo tipo;
        var obrigatorias = new LinkedHashSet<Categoria>();
        int maxBytes, prazoMs;
        try {
            byte[] bytes = corpo.ler();
            if (bytes.length > MAX_BODY) return erro(400, "INVALID_REQUEST", id);
            req = EntradaJsonKe.ler(bytes, Requisicao.class);
            escopo = new EscopoKe(req.repositorio(), req.commitSha(), req.geracao());
            tipo = CompiladorContexto.Tipo.valueOf(req.tipo());
            modo = req.modo() == null ? Modo.HIBRIDA : Modo.valueOf(req.modo().toUpperCase(Locale.ROOT));
            obrigatorias.addAll(tipo.obrigatorias);
            if (req.categoriasObrigatorias() != null)
                for (String c : req.categoriasObrigatorias()) obrigatorias.add(Categoria.valueOf(c));
            maxBytes = req.maxBytes() == null ? MAX_BYTES : req.maxBytes();
            prazoMs = req.prazoMs() == null ? 10_000 : req.prazoMs();
            ServicoRecuperacaoHibrida.validarConsulta(req.objetivo(), modo, 60, 10);
            if (!Integer.valueOf(1).equals(req.schemaVersion()) || req.tarefaRef() == null ||
                !req.tarefaRef().matches("[A-Za-z0-9._-]{1,64}") || maxBytes < MIN_BYTES || maxBytes > MAX_BYTES ||
                prazoMs < 100 || prazoMs > 30_000 || FiltroSegredos.temSegredo(req.objetivo()))
                return erro(400, "INVALID_REQUEST", id);
        } catch (Exception e) { return erro(400, "INVALID_REQUEST", id); }

        var identidade = politica.autorizar(authorization, escopo);
        if (identidade.isEmpty()) return erro(403, "DENIED", id);
        try {
            var unicos = new LinkedHashMap<String,Evidencia>();
            var executadas = new ArrayList<ConsultaExecutada>();
            boolean prazoEsgotado = false;
            // Integridade verificada uma vez antes do plano e outra depois, não a cada consulta.
            var entradas = recuperacao.verificarSnapshot(escopo);
            var plano = CompiladorContexto.planejar(req.objetivo());
            for (int i = 0; i < plano.size(); i++) {
                var consulta = plano.get(i);
                // Só o objetivo completo usa embedding; identificadores e termos são lexicais.
                Modo usado = i == 0 ? modo : Modo.LEXICAL;
                String nomeModo = usado.name().toLowerCase(Locale.ROOT);
                prazoEsgotado |= (nanos.getAsLong() - inicio) / 1_000_000 >= prazoMs;
                String hash = HashesKe.sha256(consulta.texto());
                if (prazoEsgotado) {
                    executadas.add(new ConsultaExecutada(hash, consulta.motivo(), nomeModo, "NOT_SEARCHED"));
                    continue;
                }
                for (var r : recuperacao.buscarVerificado(consulta.texto(), escopo, usado, 60, 10, entradas)) {
                    if (!verificavel(r, escopo)) return erro(409, "STALE", id);
                    String evidenceId = HashesKe.sha256(String.join("\n", r.geracao(), r.caminho(),
                        r.linhaInicio() + ":" + r.linhaFim(), r.conteudoHash())).substring(0, 32);
                    unicos.putIfAbsent(evidenceId, new Evidencia(evidenceId,
                        CompiladorContexto.classificar(r.caminho()),
                        r.caminho().startsWith("openspec/specs/") ? "NORMATIVO" : "NAO_NORMATIVO",
                        r.caminho(), r.linhaInicio(), r.linhaFim(), r.conteudoHash(), r.conteudo(), "nao_confiavel"));
                }
                executadas.add(new ConsultaExecutada(hash, consulta.motivo(), nomeModo, "SEARCHED"));
            }
            recuperacao.verificarSnapshot(escopo);
            var porCategoria = new EnumMap<Categoria,List<Evidencia>>(Categoria.class);
            unicos.values().forEach(e -> porCategoria.computeIfAbsent(e.categoria(), k -> new ArrayList<>()).add(e));

            var selecionadas = new ArrayList<Evidencia>();
            for (var candidata : CompiladorContexto.intercalar(porCategoria, obrigatorias)) {
                selecionadas.add(candidata);
                var parcial = montar(id, req.tarefaRef(), escopo, executadas, unicos.size(), porCategoria,
                    selecionadas, obrigatorias, prazoEsgotado, maxBytes);
                // Trecho que não cabe é omitido inteiro; nunca há corte.
                if (mapper.writeValueAsBytes(parcial).length > maxBytes) selecionadas.removeLast();
            }
            var pacote = montar(id, req.tarefaRef(), escopo, executadas, unicos.size(), porCategoria,
                selecionadas, obrigatorias, prazoEsgotado, maxBytes);
            byte[] bytes = mapper.writeValueAsBytes(pacote);
            if (bytes.length > maxBytes) return erro(400, "INVALID_REQUEST", id);
            if (!politica.autorizar(authorization, escopo).equals(identidade)) return erro(403, "DENIED", id);
            log.info("ke_tarefa correlacao={} status={} consultas={} evidencias={} bytes={}",
                id, pacote.status(), executadas.size(), selecionadas.size(), bytes.length);
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_JSON).body(bytes);
        } catch (ServicoRecuperacaoHibrida.SnapshotIndisponivel e) {
            return erro(409, "STALE", id);
        } catch (Exception e) {
            return erro(503, "UNAVAILABLE", id);
        }
    }

    private static boolean verificavel(ResultadoHibrido r, EscopoKe e) {
        EscopoKe.validarCaminho(r.caminho());
        return r.linhaInicio() >= 1 && r.linhaFim() >= r.linhaInicio()
            && e.repositorio().equals(r.repositorio()) && e.commitSha().equals(r.commitSha())
            && e.geracao().equals(r.geracao()) && EmbeddingKeV1.DIGEST.equals(r.modeloDigest())
            && ServicoRecuperacaoHibrida.TRANSFORMACAO.equals(r.transformacao())
            && HashesKe.sha256(r.conteudo()).equals(r.conteudoHash()) && !FiltroSegredos.temSegredo(r.conteudo());
    }

    private Pacote montar(String id, String tarefa, EscopoKe e, List<ConsultaExecutada> consultas, int candidatas,
            Map<Categoria,List<Evidencia>> porCategoria, List<Evidencia> selecionadas,
            Set<Categoria> obrigatorias, boolean prazoEsgotado, int maxBytes) {
        var cobertura = new ArrayList<Cobertura>();
        var lacunas = new ArrayList<String>();
        boolean ausente = false, semEspaco = false;
        for (var c : Categoria.values()) {
            boolean obrigatoria = obrigatorias.contains(c);
            String status;
            if (selecionadas.stream().anyMatch(x -> x.categoria() == c)) status = "COVERED";
            else if (porCategoria.containsKey(c)) status = "TRUNCATED";
            else status = prazoEsgotado ? "NOT_SEARCHED" : "MISSING";
            if (!obrigatoria && status.equals("MISSING")) continue;
            cobertura.add(new Cobertura(c, obrigatoria, status));
            if (obrigatoria && !status.equals("COVERED")) {
                lacunas.add("categoria obrigatória " + c + ": " + status);
                if (status.equals("TRUNCATED")) semEspaco = true; else ausente = true;
            }
        }
        if (prazoEsgotado) lacunas.add("prazo esgotado antes de concluir o plano");
        String status = ausente ? "INSUFFICIENT_EVIDENCE" : semEspaco ? "BUDGET_EXHAUSTED" : "COMPLETE";
        return new Pacote(1, id, tarefa, status, e.repositorio(), e.commitSha(), e.geracao(), "deterministic-v1",
            consultas, List.copyOf(selecionadas), cobertura, lacunas, "NOT_EVALUATED",
            new Orcamento(maxBytes, "UNKNOWN", null, candidatas - selecionadas.size()));
    }

    private ResponseEntity<byte[]> erro(int http, String status, String id) {
        log.info("ke_tarefa correlacao={} status={}", id, status);
        var p = new Pacote(1, id, null, status, null, null, null, null, List.of(), List.of(), List.of(), List.of(),
            "NOT_EVALUATED", null);
        return ResponseEntity.status(http).cacheControl(CacheControl.noStore())
            .contentType(MediaType.APPLICATION_JSON).body(mapper.writeValueAsBytes(p));
    }
}
