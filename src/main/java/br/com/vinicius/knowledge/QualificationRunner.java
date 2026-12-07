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
class QualificationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(QualificationRunner.class);

    static final double RECALL_MIN = 0.85;
    static final double P95_MAX_MS = 500.0;
    static final double RAM_MIN_GIB = 8.0;
    static final double RAM_INCREMENT_MAX_GIB = 4.0;
    static final double GPU_MAX_MIB = 4096.0;

    private final ObjectMapper mapper;

    QualificationRunner(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void run(String... args) throws Exception {
        boolean requireGo = Arrays.asList(args).contains("--require-go");
        var root = detectRoot();
        var result = verify(root);
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));

        if (requireGo && !"GO".equals(result.get("decision"))) {
            System.exit(2);
        }
    }

    Map<String, Object> verify(Path root) {
        var checks = new LinkedHashMap<String, String>();
        var blockers = new ArrayList<String>();
        String expectedSha = gitHead(root);

        if (!gitClean(root)) {
            checks.put("workspace", "NOT_PROVEN");
            blockers.add("workspace alterado ou estado Git indisponível");
        } else {
            checks.put("workspace", "PASS");
        }

        checkM5(root, checks, blockers);
        checkHoldoutIntegrity(root, checks, blockers);
        Path evidence = root.resolve(".local/qualification");
        checkCurrentBenchmark(root, evidence, expectedSha, checks, blockers);
        checkResources(evidence, expectedSha, checks, blockers);
        checkCiImpact(evidence, expectedSha, checks, blockers);
        checkReview(root, evidence, expectedSha, checks, blockers);
        checkCi(evidence, expectedSha, checks, blockers);

        // Declarações locais não autenticam a origem nem demonstram independência.
        // Manter fechado até existir verificação reproduzível de proveniência.
        checks.put("evidence_provenance", "NOT_PROVEN");
        blockers.add("proveniência independente dos relatórios locais ainda não é verificável");

        String decision = blockers.isEmpty() ? "GO" : "NO_GO";
        Map<String, String> evidenceHashes = new LinkedHashMap<>();
        for (String name : List.of("benchmark.json", "resources.json", "ci-impact.json", "review.json", "ci.json")) {
            Path file = evidence.resolve(name);
            try {
                evidenceHashes.put(name, Files.isRegularFile(file) ? sha256(Files.readAllBytes(file)) : "NOT_FOUND");
            } catch (Exception e) {
                evidenceHashes.put(name, "ERROR");
                blockers.add("não foi possível calcular hash de " + name);
                decision = "NO_GO";
            }
        }
        return Map.of(
            "decision", decision,
            "blockers", blockers,
            "checks", checks,
            "root", root.toString(),
            "candidate_sha", expectedSha,
            "evidence_sha256", evidenceHashes
        );
    }

    private void checkHoldoutIntegrity(Path root, Map<String, String> checks, List<String> blockers) {
        Map<String, Object> result = new HoldoutIntegrityRunner(mapper).verify(root);
        if ("PASS".equals(result.get("status"))) {
            checks.put("holdout_integrity", "PASS");
        } else {
            checks.put("holdout_integrity", "NOT_PROVEN");
            blockers.add("integridade dos trechos e snapshots do holdout não comprovada");
        }
    }

    private void checkCurrentBenchmark(Path root, Path evidence, String expectedSha,
                                       Map<String, String> checks, List<String> blockers) {
        try {
            Path report = evidence.resolve("benchmark.json");
            Path queries = root.resolve("benchmark/consultas-holdout.json");
            if (!Files.isRegularFile(report) || !Files.isRegularFile(queries)) {
                checks.put("current_benchmark_metrics", "NOT_FOUND");
                blockers.add("benchmark atual ou holdout ausente");
                return;
            }
            JsonNode n = mapper.readTree(report.toFile());
            double recall = n.path("recall_at_10").asDouble(-1);
            double p95 = n.path("p95_quente_ms").asDouble(-1);
            boolean valid = !expectedSha.isBlank() && expectedSha.equals(n.path("commit_sha").asText(""))
                && sha256(Files.readAllBytes(queries)).equals(n.path("query_sha256").asText(""))
                && "GO".equals(n.path("decision").asText(""))
                && Double.isFinite(recall) && recall >= RECALL_MIN && recall <= 1
                && Double.isFinite(p95) && p95 >= 0 && p95 <= P95_MAX_MS;
            if (valid) checks.put("current_benchmark_metrics", "PASS");
            else {
                checks.put("current_benchmark_metrics", "NOT_PROVEN");
                blockers.add("benchmark não comprova métricas, holdout e SHA atuais");
            }
        } catch (Exception e) {
            checks.put("current_benchmark_metrics", "ERROR");
            blockers.add("benchmark atual inválido ou ilegível");
        }
    }

    private void checkM5(Path root, Map<String, String> checks, List<String> blockers) {
        Path f = root.resolve("benchmark/decisao-m5.json");
        if (!Files.exists(f)) {
            checks.put("decision_m5", "NOT_FOUND");
            blockers.add("benchmark/decisao-m5.json ausente");
            return;
        }
        try {
            JsonNode n = mapper.readTree(f.toFile());
            String decision = n.path("decisao").asText("");
            double recall = n.path("estrategias").path("vetorial").path("recall_at_10").asDouble(0);
            double p95 = n.path("estrategias").path("vetorial").path("p95_quente_ms").asDouble(Double.MAX_VALUE);

            if (!"GO".equals(decision)) {
                checks.put("decision_m5", "FAIL_DECISAO_" + decision);
                blockers.add("decisao-m5.json: decisao=" + decision);
            } else if (!Double.isFinite(recall) || recall < RECALL_MIN || recall > 1.0) {
                checks.put("decision_m5", "FAIL_RECALL_" + recall);
                blockers.add("recall_at_10=" + recall + " < " + RECALL_MIN);
            } else if (!Double.isFinite(p95) || p95 < 0 || p95 > P95_MAX_MS) {
                checks.put("decision_m5", "FAIL_P95_" + p95);
                blockers.add("p95=" + p95 + "ms > " + P95_MAX_MS + "ms");
            } else {
                checks.put("decision_m5", "PASS");
            }
        } catch (Exception e) {
            checks.put("decision_m5", "ERROR");
            blockers.add("Erro ao ler decisao-m5.json: " + e.getMessage());
        }
    }

    private void checkResources(Path evidence, String expectedSha, Map<String, String> checks, List<String> blockers) {
        try {
            List<Path> files;
            if (!Files.isDirectory(evidence)) {
                checks.put("resources", "NOT_FOUND");
                blockers.add("diretório de evidências de recursos ausente");
                return;
            }
            try (var stream = Files.list(evidence)) {
                files = stream.filter(p -> p.getFileName().toString().equals("resources.json")).toList();
            }
            if (files.isEmpty()) {
                checks.put("resources", "NOT_FOUND");
                blockers.add(".local/qualification/resources.json ausente");
                return;
            }
            var f = files.get(0);
            JsonNode n = mapper.readTree(f.toFile());
            String qualification = n.path("qualification").asText("");
            double ramBytes = n.path("host_ram_available_baseline_median_bytes").asDouble(0);
            double ramIncrease = n.path("ram_incremental_peak_bytes").asDouble(-1);
            double gpuMib = n.path("gpu_used_increase_mib").asDouble(Double.MAX_VALUE);

            double ramGib = ramBytes / (1024.0 * 1024.0 * 1024.0);
            String scope = n.path("scope").asText("");
            String sha = n.path("commit_sha").asText("");
            boolean controlled = "isolated-controlled".equals(scope) && !sha.isBlank() && sha.equals(expectedSha);
            if (controlled && "QUALIFIED".equals(qualification)
                    && Double.isFinite(ramGib) && ramGib >= RAM_MIN_GIB
                    && Double.isFinite(ramIncrease) && ramIncrease >= 0
                    && ramIncrease <= RAM_INCREMENT_MAX_GIB * 1024 * 1024 * 1024
                    && Double.isFinite(gpuMib) && gpuMib >= 0 && gpuMib <= GPU_MAX_MIB) {
                checks.put("resources", "PASS");
            } else {
                checks.put("resources", "NOT_PROVEN");
                blockers.add("medição de recursos não comprova SHA, isolamento e limites de RAM/VRAM");
            }
        } catch (Exception e) {
            checks.put("resources", "ERROR");
            blockers.add("Erro ao ler medicao-recursos: " + e.getMessage());
        }
    }

    private void checkCiImpact(Path evidence, String expectedSha, Map<String, String> checks, List<String> blockers) {
        try {
            Path report = evidence.resolve("ci-impact.json");
            if (!Files.isRegularFile(report)) {
                checks.put("ci_impact", "NOT_FOUND");
                blockers.add("medição controlada de impacto no CI ausente");
                return;
            }
            JsonNode n = mapper.readTree(report.toFile());
            JsonNode pairs = n.path("pairs");
            boolean valid = !expectedSha.isBlank() && expectedSha.equals(n.path("commit_sha").asText(""))
                && "isolated-controlled".equals(n.path("scope").asText(""))
                && pairs.isArray() && pairs.size() >= 5;
            List<Double> ratios = new ArrayList<>();
            String previousOrder = "";
            if (valid) for (JsonNode pair : pairs) {
                double baseline = pair.path("baseline_ms").asDouble(-1);
                double concurrent = pair.path("concurrent_ms").asDouble(-1);
                String order = pair.path("order").asText("");
                if (!Double.isFinite(baseline) || baseline <= 0 || !Double.isFinite(concurrent) || concurrent <= 0
                    || !pair.path("baseline_success").asBoolean(false) || !pair.path("concurrent_success").asBoolean(false)
                    || !("baseline-first".equals(order) || "concurrent-first".equals(order)) || order.equals(previousOrder)) {
                    valid = false;
                    break;
                }
                previousOrder = order;
                ratios.add(concurrent / baseline);
            }
            if (valid) {
                Collections.sort(ratios);
                int middle = ratios.size() / 2;
                double median = ratios.size() % 2 == 0 ? (ratios.get(middle - 1) + ratios.get(middle)) / 2 : ratios.get(middle);
                valid = Double.isFinite(median) && median <= 1.05;
            }
            if (valid) checks.put("ci_impact", "PASS");
            else {
                checks.put("ci_impact", "NOT_PROVEN");
                blockers.add("impacto no CI sem pares válidos, SHA ou limite comprovados");
            }
        } catch (Exception e) {
            checks.put("ci_impact", "ERROR");
            blockers.add("medição de impacto no CI inválida ou ilegível");
        }
    }

    private void checkReview(Path root, Path evidence, String expectedSha, Map<String, String> checks, List<String> blockers) {
        Path queries = root.resolve("benchmark/consultas-holdout.json");
        Path review = evidence.resolve("review.json");
        try {
            if (!Files.exists(queries) || !Files.exists(review)) throw new IllegalStateException("manifesto/holdout ausente");
            String queryHash = sha256(Files.readAllBytes(queries));
            JsonNode n = mapper.readTree(review.toFile());
            String status = n.path("status").asText("");
            String declaredHash = n.path("query_sha256").asText("");
            String author = n.path("author_id").asText("");
            String reviewer = n.path("reviewer_id").asText("");
            String reviewSha = n.path("commit_sha").asText("");
            if ("REVIEWED".equals(status) && queryHash.equals(declaredHash)
                    && !author.isBlank() && !reviewer.isBlank() && !author.equals(reviewer)
                    && reviewSha.equals(expectedSha) && !expectedSha.isBlank()) {
                checks.put("independent_review", "PASS");
            } else {
                checks.put("independent_review", "NOT_PROVEN");
                blockers.add("revisão independente concluída, distinta do autor e vinculada ao hash do holdout não comprovada");
            }
        } catch (Exception e) {
            checks.put("independent_review", "NOT_FOUND_OR_INVALID");
            blockers.add("evidência de revisão independente ausente ou inválida");
        }
    }

    private void checkCi(Path evidence, String expectedSha, Map<String, String> checks, List<String> blockers) {
        Path f = evidence.resolve("ci.json");
        try {
            if (!Files.exists(f)) throw new IllegalStateException("CI evidence ausente");
            JsonNode n = mapper.readTree(f.toFile());
            String sha = n.path("commit_sha").asText("");
            JsonNode jobs = n.path("jobs");
            Set<String> required = Set.of("validacao (21)", "validacao (25)", "integracao-pgvector", "validacao-merge", "security");
            Set<String> passed = new HashSet<>();
            boolean allPassed = !sha.isBlank() && sha.equals(expectedSha) && jobs.isArray();
            if (allPassed) for (JsonNode job : jobs) {
                if ("SUCCESS".equals(job.path("conclusion").asText())) passed.add(job.path("name").asText(""));
                else allPassed = false;
            }
            allPassed &= passed.containsAll(required);
            if (allPassed) checks.put("ci", "PASS");
            else {
                checks.put("ci", "NOT_PROVEN");
                blockers.add("CI não está totalmente aprovado e vinculado a um SHA");
            }
        } catch (Exception e) {
            checks.put("ci", "NOT_FOUND_OR_INVALID");
            blockers.add(".local/qualification/ci.json ausente ou inválido");
        }
    }

    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    private static String gitHead(Path root) {
        try {
            var process = new ProcessBuilder("git", "-C", root.toString(), "rev-parse", "HEAD")
                .redirectErrorStream(true).start();
            String sha = new String(process.getInputStream().readAllBytes()).trim();
            return process.waitFor() == 0 ? sha : "";
        } catch (Exception e) {
            return "";
        }
    }

    private static boolean gitClean(Path root) {
        try {
            var process = new ProcessBuilder("git", "-C", root.toString(), "status", "--porcelain")
                .redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            return process.waitFor() == 0 && output.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    static Path detectRoot() {
        Path cur = Paths.get("").toAbsolutePath();
        while (cur != null && !Files.exists(cur.resolve("benchmark/decisao-m5.json"))) {
            cur = cur.getParent();
        }
        return cur != null ? cur : Paths.get("").toAbsolutePath();
    }
}
