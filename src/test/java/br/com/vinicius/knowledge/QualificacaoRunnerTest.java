package br.com.vinicius.knowledge;

import java.nio.file.*;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class QualificacaoRunnerTest {
    private final QualificacaoRunner runner = new QualificacaoRunner(new ObjectMapper());

    @Test void historicoNaoPromoveM11() {
        var r = runner.verificar(Path.of("").toAbsolutePath());
        assertEquals("NO_GO", r.get("decisao"));
        var checks = (Map<?, ?>) r.get("checks");
        assertEquals("HISTORICAL_ONLY", checks.get("historico_m5_m6"));
        assertEquals("PASS", checks.get("politica_m11"));
        assertEquals("NOT_TESTED", checks.get("baseline_java_holdout"));
    }

    @Test void arquivoGoForjadoNaoPromove(@TempDir Path root) throws Exception {
        Files.createDirectories(root.resolve("benchmark"));
        Files.writeString(root.resolve("benchmark/decisao-m5.json"), "{\"decisao\":\"GO\"}");
        Files.writeString(root.resolve("benchmark/evidencia-ke-m11-piloto-local.json"), "{\"status\":\"PASS\"}");
        var r = runner.verificar(root);
        assertEquals("NO_GO", r.get("decisao"));
        assertEquals("FAIL", ((Map<?, ?>) r.get("checks")).get("politica_m11"));
    }

    @Test void politicaAlteradaNaoPromove(@TempDir Path root) throws Exception {
        Files.createDirectories(root.resolve("benchmark"));
        Files.writeString(root.resolve("benchmark/politica-ke-m11.json"),
            "{\"schemaVersion\":1,\"policyId\":\"KE-M11-v1\",\"recall_at_10_min\":0.1,\"p95_quente_ms_max\":99999}");
        assertEquals("NO_GO", runner.verificar(root).get("decisao"));
    }
}
