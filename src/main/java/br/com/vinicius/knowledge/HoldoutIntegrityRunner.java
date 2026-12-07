package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Confere integridade sem publicar conteúdo dos snapshots. Não avalia relevância ou independência. */
@Component
@Profile("integridade-holdout")
class HoldoutIntegrityRunner implements CommandLineRunner {
    private final ObjectMapper mapper;

    HoldoutIntegrityRunner(ObjectMapper mapper) { this.mapper = mapper; }

    @Override
    public void run(String... args) throws Exception {
        var result = verify(Path.of("").toAbsolutePath());
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
        if (!"PASS".equals(result.get("status"))) System.exit(2);
    }

    Map<String, Object> verify(Path root) {
        List<String> errors = new ArrayList<>();
        int checked = 0;
        String queryHash = "";
        String manifestHash = "";
        try {
            byte[] queryBytes = Files.readAllBytes(root.resolve("benchmark/consultas-holdout.json"));
            byte[] manifestBytes = Files.readAllBytes(root.resolve("benchmark/manifesto-holdout.json"));
            queryHash = hash(queryBytes);
            manifestHash = hash(manifestBytes);
            JsonNode queries = mapper.readTree(queryBytes);
            JsonNode manifest = mapper.readTree(manifestBytes);
            JsonNode snapshots = manifest.path("snapshots");
            JsonNode pinnedSnapshots = mapper.readTree(Files.readAllBytes(root.resolve("benchmark/snapshots.json")));
            JsonNode references = manifest.path("references");
            if (!queries.isArray() || queries.size() < 50 || !references.isArray() || !snapshots.isObject()
                || !snapshots.equals(pinnedSnapshots)
                || !queryHash.equals(manifest.path("query_sha256").asText())
                || manifest.path("queries").asInt(-1) != queries.size() || references.size() != queries.size()) {
                throw new IllegalStateException("manifesto, contagem ou hash inválido");
            }
            Map<String, JsonNode> byId = new HashMap<>();
            for (JsonNode ref : references) {
                String id = ref.path("id").asText("");
                if (id.isBlank() || byId.putIfAbsent(id, ref) != null) throw new IllegalStateException("referência duplicada");
            }
            var ids = new HashSet<String>();
            for (JsonNode query : queries) {
                String id = query.path("id").asText("");
                String repo = query.path("repo").asText("");
                String path = query.path("path").asText("");
                String commit = snapshots.path(repo).asText("");
                JsonNode reference = byId.get(id);
                int start = query.path("start").asInt(-1);
                int end = query.path("end").asInt(-1);
                if (!ids.add(id) || reference == null || !repo.matches("[A-Za-z0-9_-]+")
                    || !commit.matches("[0-9a-f]{40}") || !commit.equals(reference.path("commit").asText())
                    || path.isBlank() || path.startsWith("/") || path.contains("\\") || path.contains(":")
                    || List.of(path.split("/")).contains("..") || start < 1 || end < start) {
                    errors.add("referência inválida: " + id);
                    continue;
                }
                try {
                    String content = gitBlob(root.resolve(".local/pilot").resolve(repo), commit, path);
                    if (content.startsWith("\ufeff")) content = content.substring(1);
                    String[] lines = content.split("\\R", -1);
                    int lineCount = lines.length - (content.endsWith("\n") || content.endsWith("\r") ? 1 : 0);
                    if (end > lineCount) throw new IllegalStateException("intervalo inválido");
                    String span = String.join("\n", java.util.Arrays.copyOfRange(lines, start - 1, end));
                    if (!hash(span.getBytes(StandardCharsets.UTF_8)).equals(reference.path("span_sha256").asText())) {
                        throw new IllegalStateException("hash divergente");
                    }
                    checked++;
                } catch (Exception e) {
                    errors.add("trecho ausente ou divergente: " + id);
                }
            }
        } catch (Exception e) {
            errors.add("não foi possível validar arquivos ou manifesto");
        }
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("status", errors.isEmpty() ? "PASS" : "FAIL");
        report.put("timestamp", Instant.now().toString());
        report.put("query_sha256", queryHash);
        report.put("manifest_sha256", manifestHash);
        report.put("spans_validated", checked);
        report.put("errors", errors);
        report.put("scope", "integridade; não comprova relevância ou independência");
        return report;
    }

    private static String gitBlob(Path repo, String commit, String path) throws Exception {
        Process process = new ProcessBuilder("git", "-C", repo.toString(), "show", commit + ":" + path)
            .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        try (var executor = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            try {
                var reader = executor.submit(() -> process.getInputStream().readNBytes(10_000_001));
                byte[] bytes = reader.get(10, TimeUnit.SECONDS);
                if (bytes.length > 10_000_000 || !process.waitFor(10, TimeUnit.SECONDS) || process.exitValue() != 0) {
                    throw new IllegalStateException("blob indisponível ou grande demais");
                }
                return StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
            } finally {
                process.destroyForcibly();
            }
        }
    }

    private static String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
}
