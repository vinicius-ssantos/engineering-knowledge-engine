package br.com.vinicius.knowledge;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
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
        var checks = (java.util.Map<String, String>) resultado.get("checks");
        assertEquals("PASS", checks.get("decision_m5"),
            "check decision_m5 deve ser PASS. checks=" + checks);
    }

    @Test
    void checkRecursosEhPass() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var checks = (java.util.Map<String, String>) resultado.get("checks");
        assertEquals("PASS", checks.get("resources"),
            "check resources deve ser PASS. checks=" + checks);
    }

    @Test
    void semBloqueadores() {
        var resultado = runner.verify(RAIZ);
        @SuppressWarnings("unchecked")
        var blockers = (java.util.List<String>) resultado.get("blockers");
        assertTrue(blockers.isEmpty(), "Não deve haver bloqueadores. blockers=" + blockers);
    }
}
