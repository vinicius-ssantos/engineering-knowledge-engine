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
    void decisaoM5EhGO() {
        var resultado = runner.verify(RAIZ);
        assertEquals("GO", resultado.get("decision"),
            "decisao-m5.json deve retornar GO. Blockers: " + resultado.get("blockers"));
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
    void checkRecursosEhPass() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var checks = (Map<String, String>) resultado.get("checks");
        assertEquals("PASS", checks.get("resources"),
            "check resources deve ser PASS. checks=" + checks);
    }

    @Test
    void semBloqueadores() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var blockers = (List<String>) resultado.get("blockers");
        assertTrue(blockers.isEmpty(), "Não deve haver bloqueadores. blockers=" + blockers);
    }

    @Nested
    class ErrorBranches {

        private final QualificationRunner unitRunner = new QualificationRunner(new ObjectMapper());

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
    }
}
