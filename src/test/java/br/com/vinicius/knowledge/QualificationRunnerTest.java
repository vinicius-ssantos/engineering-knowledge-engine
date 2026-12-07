package br.com.vinicius.knowledge;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("qualificacao")
class QualificationRunnerTest {

    @Autowired
    QualificationRunner runner;

    private static final Path RAIZ = Paths.get(
        System.getProperty("user.dir")).toAbsolutePath();

    @Test
    void keM5EhGO_MasM0PermaneceNoGoSemEvidenciasCompletas() {
        var resultado = runner.verify(RAIZ);
        assertEquals("NO_GO", resultado.get("decision"),
            "KE-M0 não pode herdar o GO parcial do M5. Blockers: " + resultado.get("blockers"));
    }

    @Test
    void checkM5EhPass() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var checks = (Map<String, String>) resultado.get("checks");
        assertEquals("PASS", checks.get("decision_m5"),
            "check decision_m5 deve ser PASS. checks=" + checks);
    }

    @Test
    void checkRecursosAusentesNaoQualificaM0() throws Exception {
        Path dir = Files.createTempDirectory("ke-test-resources-missing");
        var resultado = runner.verify(dir);
        @SuppressWarnings("unchecked")
        var checks = (Map<String, String>) resultado.get("checks");
        assertEquals("NOT_FOUND", checks.get("resources"),
            "Evidência externa de recursos ausente não pode qualificar. checks=" + checks);
    }

    @Test
    void bloqueadoresDeEvidenciaSaoListados() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var blockers = (List<String>) resultado.get("blockers");
        assertFalse(blockers.isEmpty(), "Evidências incompletas precisam bloquear GO.");
    }

    @Test
    void procedenciaNaoVerificadaBloqueiaQualificacao() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var checks = (Map<String, String>) resultado.get("checks");
        assertEquals("NOT_PROVEN", checks.get("evidence_provenance"));
        assertEquals("NO_GO", resultado.get("decision"));
        assertNotNull(resultado.get("candidate_sha"));
        @SuppressWarnings("unchecked")
        var hashes = (Map<String, String>) resultado.get("evidence_sha256");
        assertTrue(hashes.containsKey("ci.json"));
    }

    @Nested
    class ErrorBranches {

        private final QualificationRunner unitRunner = new QualificationRunner(new ObjectMapper());

        @Test
        void recursosEImpactoCiExigemMedidasCompletas() throws Exception {
            Path dir = Files.createTempDirectory("ke-test-resource-ci");
            assertEquals(0, new ProcessBuilder("git", "init", "-q", dir.toString()).start().waitFor());
            assertEquals(0, new ProcessBuilder("git", "-C", dir.toString(), "-c", "user.name=Test", "-c", "user.email=test@example.invalid", "commit", "--allow-empty", "-qm", "fixture").start().waitFor());
            var rev = new ProcessBuilder("git", "-C", dir.toString(), "rev-parse", "HEAD").start();
            String sha = new String(rev.getInputStream().readAllBytes()).trim();
            assertEquals(0, rev.waitFor());
            Path evidence = Files.createDirectories(dir.resolve(".local/qualification"));
            Path resources = evidence.resolve("resources.json");
            String resourceTemplate = "{\"commit_sha\":\"%s\",\"scope\":\"isolated-controlled\",\"qualification\":\"QUALIFIED\",\"host_ram_available_baseline_median_bytes\":8589934592,\"gpu_used_increase_mib\":100%s}";
            Files.writeString(resources, resourceTemplate.formatted(sha, ""));
            @SuppressWarnings("unchecked") var missingRam = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", missingRam.get("resources"));
            assertEquals("NOT_FOUND", missingRam.get("ci_impact"));
            Files.writeString(resources, resourceTemplate.formatted(sha, ",\"ram_incremental_peak_bytes\":4294967297"));
            @SuppressWarnings("unchecked") var excessiveRam = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", excessiveRam.get("resources"));
            Files.writeString(resources, resourceTemplate.formatted(sha, ",\"ram_incremental_peak_bytes\":4294967296"));
            String first = "{\"baseline_ms\":100,\"concurrent_ms\":104,\"baseline_success\":true,\"concurrent_success\":true,\"order\":\"baseline-first\"}";
            String second = first.replace("baseline-first", "concurrent-first");
            Path impact = evidence.resolve("ci-impact.json");
            String prefix = "{\"commit_sha\":\"" + sha + "\",\"scope\":\"isolated-controlled\",\"pairs\":[";
            Files.writeString(impact, prefix + String.join(",", first, second, first, second) + "]}");
            @SuppressWarnings("unchecked") var tooFew = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", tooFew.get("ci_impact"));
            Files.writeString(impact, prefix + String.join(",", first, second, first, second, first).replace("104", "106") + "]}");
            @SuppressWarnings("unchecked") var slow = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", slow.get("ci_impact"));
            Files.writeString(impact, prefix + String.join(",", first, second, first, second, first) + "]}");
            var result = unitRunner.verify(dir);
            @SuppressWarnings("unchecked") var checks = (Map<String, String>) result.get("checks");
            assertEquals("PASS", checks.get("resources"));
            assertEquals("PASS", checks.get("ci_impact"));
            assertEquals("NO_GO", result.get("decision"));
        }

        @Test
        void benchmarkAtualExigeShaHoldoutEMetas() throws Exception {
            Path dir = Files.createTempDirectory("ke-test-benchmark-current");
            assertEquals(0, new ProcessBuilder("git", "init", "-q", dir.toString()).start().waitFor());
            assertEquals(0, new ProcessBuilder("git", "-C", dir.toString(), "-c", "user.name=Test", "-c", "user.email=test@example.invalid", "commit", "--allow-empty", "-qm", "fixture").start().waitFor());
            var rev = new ProcessBuilder("git", "-C", dir.toString(), "rev-parse", "HEAD").start();
            String sha = new String(rev.getInputStream().readAllBytes()).trim();
            assertEquals(0, rev.waitFor());
            Path benchmark = Files.createDirectories(dir.resolve("benchmark"));
            byte[] holdout = "[]".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            Files.write(benchmark.resolve("consultas-holdout.json"), holdout);
            String hash = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(holdout));
            Path evidence = Files.createDirectories(dir.resolve(".local/qualification"));
            Path report = evidence.resolve("benchmark.json");
            String template = "{\"commit_sha\":\"%s\",\"query_sha256\":\"%s\",\"decision\":\"GO\",\"recall_at_10\":%s,\"p95_quente_ms\":100}";
            Files.writeString(report, template.formatted(sha, hash, "0.84"));
            @SuppressWarnings("unchecked") var badMetric = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", badMetric.get("current_benchmark_metrics"));
            Files.writeString(report, template.formatted("outro-sha", hash, "0.92"));
            @SuppressWarnings("unchecked") var badSha = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", badSha.get("current_benchmark_metrics"));
            Files.writeString(report, template.formatted(sha, "outro-hash", "0.92"));
            @SuppressWarnings("unchecked") var badHash = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", badHash.get("current_benchmark_metrics"));
            Files.writeString(report, template.formatted(sha, hash, "0.92"));
            var result = unitRunner.verify(dir);
            @SuppressWarnings("unchecked") var checks = (Map<String, String>) result.get("checks");
            assertEquals("PASS", checks.get("current_benchmark_metrics"));
            assertEquals("NO_GO", result.get("decision"));
        }

        @Test
        void checkM5ArquivoAusenteRetornaNotFound() throws Exception {
            Path tempDir = Files.createTempDirectory("ke-test-m5-absent");
            Files.createDirectories(tempDir.resolve("benchmark"));

            var result = unitRunner.verify(tempDir);
            @SuppressWarnings("unchecked")
            var checks = (Map<String, String>) result.get("checks");
            @SuppressWarnings("unchecked")
            var blockers = (List<String>) result.get("blockers");

            assertEquals("NOT_FOUND", checks.get("decision_m5"));
            assertFalse(blockers.isEmpty());
        }

        @Test
        void checkM5JsonCorompidoRetornaFailDecisao() throws Exception {
            Path tempDir = Files.createTempDirectory("ke-test-m5-corrupt");
            Path benchDir = Files.createDirectories(tempDir.resolve("benchmark"));
            Files.writeString(benchDir.resolve("decisao-m5.json"), "{}");

            var result = unitRunner.verify(tempDir);
            @SuppressWarnings("unchecked")
            var checks = (Map<String, String>) result.get("checks");

            assertTrue(checks.get("decision_m5").startsWith("FAIL_DECISAO_"),
                "Esperado FAIL_DECISAO_*, recebido: " + checks.get("decision_m5"));
        }

        @Test
        void checkM5RecallBaixoRetornaFailRecall() throws Exception {
            Path tempDir = Files.createTempDirectory("ke-test-m5-recall");
            Path benchDir = Files.createDirectories(tempDir.resolve("benchmark"));
            String json = """
                {"decisao":"GO","estrategias":{"vetorial":{"recall_at_10":0.70,"p95_quente_ms":100.0}}}
                """;
            Files.writeString(benchDir.resolve("decisao-m5.json"), json);

            var result = unitRunner.verify(tempDir);
            @SuppressWarnings("unchecked")
            var checks = (Map<String, String>) result.get("checks");

            assertTrue(checks.get("decision_m5").startsWith("FAIL_RECALL_"),
                "Esperado FAIL_RECALL_*, recebido: " + checks.get("decision_m5"));
        }

        @Test
        void checkM5RejeitaMetricaForaDoDominio() throws Exception {
            Path dir = Files.createTempDirectory("ke-test-m5-invalid");
            Path benchmark = Files.createDirectories(dir.resolve("benchmark"));
            Files.writeString(benchmark.resolve("decisao-m5.json"), """
                {"decisao":"GO","estrategias":{"vetorial":{"recall_at_10":1.5,"p95_quente_ms":100}}}
                """);
            @SuppressWarnings("unchecked")
            var checks = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertTrue(checks.get("decision_m5").startsWith("FAIL_RECALL_"));
            Files.writeString(benchmark.resolve("decisao-m5.json"), """
                {"decisao":"GO","estrategias":{"vetorial":{"recall_at_10":0.92,"p95_quente_ms":-1}}}
                """);
            @SuppressWarnings("unchecked")
            var checksLatency = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertTrue(checksLatency.get("decision_m5").startsWith("FAIL_P95_"));
        }

        @Test
        void checkResourcesSemArquivoRetornaNotFound() throws Exception {
            Path tempDir = Files.createTempDirectory("ke-test-resources-absent");
            Path benchDir = Files.createDirectories(tempDir.resolve("benchmark"));
            String decisaoJson = """
                {"decisao":"GO","estrategias":{"vetorial":{"recall_at_10":0.92,"p95_quente_ms":264.0}}}
                """;
            Files.writeString(benchDir.resolve("decisao-m5.json"), decisaoJson);

            var result = unitRunner.verify(tempDir);
            @SuppressWarnings("unchecked")
            var checks = (Map<String, String>) result.get("checks");

            assertEquals("NOT_FOUND", checks.get("resources"));
        }

        @Test
        void revisaoNaoRevisadaEciAusenteBloqueiam() throws Exception {
            Path tempDir = Files.createTempDirectory("ke-test-m0-gates");
            Path benchDir = Files.createDirectories(tempDir.resolve("benchmark"));
            Files.writeString(benchDir.resolve("decisao-m5.json"), """
                {"decisao":"GO","estrategias":{"vetorial":{"recall_at_10":0.92,"p95_quente_ms":100}}}
                """);
            Files.writeString(benchDir.resolve("medicao-recursos-a.json"), """
                {"qualification":"QUALIFIED","scope":"host-shared-observational-not-isolated","host_ram_available_baseline_median_bytes":8589934592,"gpu_used_increase_mib":100}
                """);
            Files.writeString(benchDir.resolve("consultas-holdout.json"), "[]");
            Files.writeString(benchDir.resolve("manifesto-revisao-local.json"), """
                {"status":"PREPARED_NOT_REVIEWED"}
                """);
            Path evidence = Files.createDirectories(tempDir.resolve(".local/qualification"));
            Files.copy(benchDir.resolve("manifesto-revisao-local.json"), evidence.resolve("review.json"));

            var result = unitRunner.verify(tempDir);
            @SuppressWarnings("unchecked")
            var checks = (Map<String, String>) result.get("checks");
            assertEquals("NOT_PROVEN", checks.get("independent_review"));
            assertEquals("NOT_FOUND_OR_INVALID", checks.get("ci"));
            assertEquals("NO_GO", result.get("decision"));
        }

        @Test
        void ciIncompletoEWorkspaceAlteradoNaoPassam() throws Exception {
            Path dir = Files.createTempDirectory("ke-test-ci");
            assertEquals(0, new ProcessBuilder("git", "init", "-q", dir.toString()).start().waitFor());
            assertEquals(0, new ProcessBuilder("git", "-C", dir.toString(), "-c", "user.name=Test", "-c", "user.email=test@example.invalid", "commit", "--allow-empty", "-qm", "fixture").start().waitFor());
            var rev = new ProcessBuilder("git", "-C", dir.toString(), "rev-parse", "HEAD").start();
            String sha = new String(rev.getInputStream().readAllBytes()).trim();
            assertEquals(0, rev.waitFor());
            Path bench = Files.createDirectories(dir.resolve(".local/qualification"));
            Files.writeString(bench.resolve("ci.json"),
                "{\"commit_sha\":\"" + sha + "\",\"jobs\":[{\"name\":\"validacao (21)\",\"conclusion\":\"SUCCESS\"}]}");
            var result = unitRunner.verify(dir);
            @SuppressWarnings("unchecked") var checks = (Map<String, String>) result.get("checks");
            assertEquals("NOT_PROVEN", checks.get("ci"));
            assertEquals("NOT_PROVEN", checks.get("workspace"));
            assertEquals("NO_GO", result.get("decision"));
            String successJobs = "{\"name\":\"validacao (21)\",\"conclusion\":\"SUCCESS\"},"
                + "{\"name\":\"validacao (25)\",\"conclusion\":\"SUCCESS\"},"
                + "{\"name\":\"security\",\"conclusion\":\"SUCCESS\"}";
            Files.writeString(bench.resolve("ci.json"), "{\"commit_sha\":\"" + sha + "\",\"jobs\":[" + successJobs + "]}");
            @SuppressWarnings("unchecked") var withoutIntegration = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", withoutIntegration.get("ci"));
            Files.writeString(bench.resolve("ci.json"), "{\"commit_sha\":\"" + sha + "\",\"jobs\":[" + successJobs
                + ",{\"name\":\"integracao-pgvector\",\"conclusion\":\"SUCCESS\"}]}");
            @SuppressWarnings("unchecked") var withIntegration = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("NOT_PROVEN", withIntegration.get("ci"));
            Files.writeString(bench.resolve("ci.json"), "{\"commit_sha\":\"" + sha + "\",\"jobs\":[" + successJobs
                + ",{\"name\":\"integracao-pgvector\",\"conclusion\":\"SUCCESS\"}"
                + ",{\"name\":\"validacao-merge\",\"conclusion\":\"SUCCESS\"}]}");
            @SuppressWarnings("unchecked") var withMerge = (Map<String, String>) unitRunner.verify(dir).get("checks");
            assertEquals("PASS", withMerge.get("ci"));
        }
    }
}
