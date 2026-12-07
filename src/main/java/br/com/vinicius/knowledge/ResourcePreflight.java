package br.com.vinicius.knowledge;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Pré-verificação somente de leitura; não executa inferência nem gerencia serviços. */
@Component
@Profile("recursos-preflight")
class ResourcePreflight implements CommandLineRunner {
    static final long GIB = 1024L * 1024 * 1024;
    private final ObjectMapper mapper;
    private final String model;
    private final String digest;

    ResourcePreflight(ObjectMapper mapper,
                      @Value("${spring.ai.ollama.embedding.model}") String model,
                      @Value("${ke.modelo-digest}") String digest) {
        this.mapper = mapper;
        this.model = model;
        this.digest = digest;
    }

    @Override
    public void run(String... args) throws Exception {
        List<Map<String, Object>> samples = new ArrayList<>();
        List<String> blockers = new ArrayList<>();
        String sha = git("rev-parse", "HEAD");
        String status = git("status", "--porcelain");
        if (sha == null || !sha.matches("[0-9a-f]{40}") || status == null || !status.isBlank()) {
            blockers.add("SHA ou estado limpo do workspace não comprovado");
        }
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        long disk = Path.of(".").toAbsolutePath().toFile().getUsableSpace();
        if (disk < 15 * GIB) blockers.add("disco livre inferior a 15 GiB");
        try {
            JsonNode tags = get(client, "/api/tags");
            JsonNode running = get(client, "/api/ps");
            validateOllama(tags, running, model, digest, blockers);
        } catch (Exception e) {
            blockers.add("estado Ollama indisponível ou inválido");
        }
        for (int i = 0; i < 5; i++) {
            long ram = ((OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean()).getFreeMemorySize();
            long gpu = gpuUsedMiB();
            samples.add(Map.of("timestamp", Instant.now().toString(), "ram_available_bytes", ram, "gpu_used_mib", gpu));
            if (ram < 8 * GIB) blockers.add("RAM livre inferior a 8 GiB na amostra " + (i + 1));
            if (gpu < 0) blockers.add("VRAM indisponível na amostra " + (i + 1));
            if (i < 4) Thread.sleep(1000);
        }
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(Map.of(
            "status", blockers.isEmpty() ? "READY" : "BLOCKED", "candidate_sha", sha == null ? "" : sha, "disk_available_bytes", disk,
            "model", model, "expected_digest", digest, "samples", samples, "blockers", blockers,
            "qualification", "NOT_PROVEN")));
        if (!blockers.isEmpty()) System.exit(2);
    }

    static void validateOllama(JsonNode tags, JsonNode running, String model, String digest, List<String> blockers) {
        boolean found = false;
        if (!tags.path("models").isArray()) {
            blockers.add("lista de modelos indisponível");
            return;
        }
        for (JsonNode entry : tags.path("models")) {
            if (model.equals(entry.path("name").asText()) && digest.equals(entry.path("digest").asText())) found = true;
        }
        if (!found) blockers.add("modelo ou digest esperado ausente");
        if (!running.path("models").isArray()) blockers.add("estado dos modelos indisponível");
        else for (JsonNode entry : running.path("models")) {
            if (!model.equals(entry.path("name").asText()) || !digest.equals(entry.path("digest").asText())) {
                blockers.add("outro modelo ou digest carregado");
            }
        }
    }

    private static String git(String... args) {
        try {
            List<String> command = new ArrayList<>();
            command.add("git");
            command.addAll(List.of(args));
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            if (!process.waitFor(3, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return null;
            }
            if (process.exitValue() != 0) return null;
            return new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return null;
        }
    }

    private JsonNode get(HttpClient client, String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:11434" + path))
            .timeout(Duration.ofSeconds(3)).GET().build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IllegalStateException("Ollama HTTP inválido");
        return mapper.readTree(response.body());
    }

    private static long gpuUsedMiB() {
        try {
            Process process = new ProcessBuilder("nvidia-smi", "--query-gpu=memory.used", "--format=csv,noheader,nounits")
                .redirectErrorStream(true).start();
            if (!process.waitFor(3, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return -1;
            }
            if (process.exitValue() != 0) return -1;
            String[] values = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).trim().split("\\R");
            long sum = 0;
            for (String value : values) {
                long used = Long.parseLong(value.trim());
                if (used < 0) return -1;
                sum = Math.addExact(sum, used);
            }
            return sum;
        } catch (Exception e) {
            return -1;
        }
    }
}
