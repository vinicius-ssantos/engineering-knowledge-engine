package br.com.vinicius.knowledge;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Gate de qualificação KE-M0 em Java; equivalente a qualificar_m0.py.
 * Perfil 'qualificacao': lê benchmark JSONs e imprime relatório GO/NO-GO.
 * Saída JSON para stdout; exit code 2 se flag --require-go e decisão != GO.
 */
@Component
@Profile("qualificacao")
class QualificacaoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(QualificacaoRunner.class);

    static final double RECALL_MIN = 0.80;
    static final double P95_MAX_MS = 500.0;
    static final double RAM_MIN_GIB = 4.0;
    static final double GPU_MAX_MIB = 4096.0;

    private final ObjectMapper mapper;

    QualificacaoRunner(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void run(String... args) throws Exception {
        boolean requireGo = Arrays.asList(args).contains("--require-go");
        var root = detectarRaiz();
        var resultado = verificar(root);
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resultado));

        if (requireGo && !"GO".equals(resultado.get("decisao"))) {
            System.exit(2);
        }
    }

    Map<String, Object> verificar(Path root) {
        var checks = new LinkedHashMap<String, String>();
        var bloqueadores = new ArrayList<String>();

        verificarM5(root, checks, bloqueadores);
        verificarRecursos(root, checks, bloqueadores);

        String decisao = bloqueadores.isEmpty() ? "GO" : "NO_GO";
        return Map.of(
            "decisao", decisao,
            "bloqueadores", bloqueadores,
            "checks", checks,
            "root", root.toString()
        );
    }

    private void verificarM5(Path root, Map<String, String> checks, List<String> bloqueadores) {
        Path f = root.resolve("benchmark/decisao-m5.json");
        if (!Files.exists(f)) {
            checks.put("decisao_m5", "NOT_FOUND");
            bloqueadores.add("benchmark/decisao-m5.json ausente");
            return;
        }
        try {
            JsonNode n = mapper.readTree(f.toFile());
            String decisao = n.path("decisao").asText("");
            double recall = n.path("estrategias").path("vetorial").path("recall_at_10").asDouble(0);
            double p95 = n.path("estrategias").path("vetorial").path("p95_quente_ms").asDouble(Double.MAX_VALUE);

            if (!"GO".equals(decisao)) {
                checks.put("decisao_m5", "FAIL_DECISAO_" + decisao);
                bloqueadores.add("decisao-m5.json: decisao=" + decisao);
            } else if (recall < RECALL_MIN) {
                checks.put("decisao_m5", "FAIL_RECALL_" + recall);
                bloqueadores.add("recall_at_10=" + recall + " < " + RECALL_MIN);
            } else if (p95 > P95_MAX_MS) {
                checks.put("decisao_m5", "FAIL_P95_" + p95);
                bloqueadores.add("p95=" + p95 + "ms > " + P95_MAX_MS + "ms");
            } else {
                checks.put("decisao_m5", "PASS");
            }
        } catch (Exception e) {
            checks.put("decisao_m5", "ERROR");
            bloqueadores.add("Erro ao ler decisao-m5.json: " + e.getMessage());
        }
    }

    private void verificarRecursos(Path root, Map<String, String> checks, List<String> bloqueadores) {
        try {
            var arquivos = Files.list(root.resolve("benchmark"))
                .filter(p -> p.getFileName().toString().startsWith("medicao-recursos"))
                .toList();
            if (arquivos.isEmpty()) {
                checks.put("recursos", "NOT_FOUND");
                bloqueadores.add("benchmark/medicao-recursos*.json ausente");
                return;
            }
            var f = arquivos.get(0);
            JsonNode n = mapper.readTree(f.toFile());
            String qualif = n.path("qualification").asText("");
            double ramBytes = n.path("host_ram_available_baseline_median_bytes").asDouble(0);
            double gpuMib = n.path("gpu_used_increase_mib").asDouble(Double.MAX_VALUE);

            double ramGib = ramBytes / (1024.0 * 1024.0 * 1024.0);
            if ("QUALIFIED".equals(qualif) || (ramGib >= RAM_MIN_GIB && gpuMib <= GPU_MAX_MIB)) {
                checks.put("recursos", "PASS");
            } else {
                checks.put("recursos", "FAIL ram=" + String.format("%.1f", ramGib) + "GiB gpu=" + gpuMib + "MiB");
                bloqueadores.add("recursos fora dos thresholds");
            }
        } catch (Exception e) {
            checks.put("recursos", "ERROR");
            bloqueadores.add("Erro ao ler medicao-recursos: " + e.getMessage());
        }
    }

    static Path detectarRaiz() {
        Path cur = Paths.get("").toAbsolutePath();
        while (cur != null && !Files.exists(cur.resolve("benchmark/decisao-m5.json"))) {
            cur = cur.getParent();
        }
        return cur != null ? cur : Paths.get("").toAbsolutePath();
    }
}
