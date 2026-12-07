package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class HoldoutIntegrityRunnerTest {
    @Test
    void confereObjetoFixoERejeitaTrechoOuManifestoAdulterado() throws Exception {
        Path root = Files.createTempDirectory("holdout-integrity-test");
        Path repo = Files.createDirectories(root.resolve(".local/pilot/repo"));
        Path benchmark = Files.createDirectories(root.resolve("benchmark"));
        assertEquals(0, new ProcessBuilder("git", "init", "-q", repo.toString()).start().waitFor());
        Files.writeString(repo.resolve("doc.txt"), "primeira\nsegunda\nterceira\n");
        assertEquals(0, new ProcessBuilder("git", "-C", repo.toString(), "add", "doc.txt").start().waitFor());
        assertEquals(0, new ProcessBuilder("git", "-C", repo.toString(), "-c", "user.name=Test", "-c", "user.email=test@example.invalid", "commit", "-qm", "fixture").start().waitFor());
        var rev = new ProcessBuilder("git", "-C", repo.toString(), "rev-parse", "HEAD").start();
        String sha = new String(rev.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        assertEquals(0, rev.waitFor());
        Path snapshots = benchmark.resolve("snapshots.json");
        Files.writeString(snapshots, "{\"repo\":\"" + sha + "\"}");
        String query = java.util.stream.IntStream.range(0, 50)
            .mapToObj(i -> "{\"id\":\"H" + i + "\",\"repo\":\"repo\",\"path\":\"doc.txt\",\"start\":2,\"end\":3}")
            .collect(java.util.stream.Collectors.joining(",", "[", "]"));
        Files.writeString(benchmark.resolve("consultas-holdout.json"), query);
        String manifest = "{\"queries\":50,\"query_sha256\":\"%s\",\"snapshots\":{\"repo\":\"%s\"},\"references\":[%s]}";
        java.util.function.Function<String, String> references = digest -> java.util.stream.IntStream.range(0, 50)
            .mapToObj(i -> "{\"id\":\"H" + i + "\",\"commit\":\"" + sha + "\",\"span_sha256\":\"" + digest + "\"}")
            .collect(java.util.stream.Collectors.joining(","));
        Path file = benchmark.resolve("manifesto-holdout.json");
        Files.writeString(file, manifest.formatted(hash(query), sha, references.apply(hash("segunda\nterceira"))));
        var verifier = new HoldoutIntegrityRunner(new ObjectMapper());
        var valid = verifier.verify(root);
        assertEquals("PASS", valid.get("status"));
        assertEquals(50, valid.get("spans_validated"));
        var gate = new QualificationRunner(new ObjectMapper());
        @SuppressWarnings("unchecked") var checks = (java.util.Map<String, String>) gate.verify(root).get("checks");
        assertEquals("PASS", checks.get("holdout_integrity"));
        Files.writeString(snapshots, "{\"repo\":\"" + "a".repeat(40) + "\"}");
        assertEquals("FAIL", verifier.verify(root).get("status"));
        var invalid = gate.verify(root);
        @SuppressWarnings("unchecked") var invalidChecks = (java.util.Map<String, String>) invalid.get("checks");
        assertEquals("NOT_PROVEN", invalidChecks.get("holdout_integrity"));
        assertEquals("NO_GO", invalid.get("decision"));
        Files.writeString(snapshots, "{\"repo\":\"" + sha + "\"}");
        Files.writeString(file, manifest.formatted(hash(query), sha, references.apply(hash("conteúdo errado"))));
        assertEquals("FAIL", verifier.verify(root).get("status"));
        Files.writeString(benchmark.resolve("consultas-holdout.json"), query + " ");
        assertEquals("FAIL", verifier.verify(root).get("status"));
    }

    private static String hash(String value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
    }
}
