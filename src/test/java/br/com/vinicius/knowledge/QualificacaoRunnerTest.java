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
class QualificacaoRunnerTest {

    @Autowired
    QualificacaoRunner runner;

    private static final Path RAIZ = Paths.get(
        System.getProperty("user.dir")).toAbsolutePath();

    @Test
    void decisaoM5EhGO() {
        var resultado = runner.verificar(RAIZ);
        assertEquals("GO", resultado.get("decisao"),
            "decisao-m5.json deve retornar GO. Bloqueadores: " + resultado.get("bloqueadores"));
    }

    @Test
    void checkM5EhPass() {
        var resultado = runner.verificar(RAIZ);
        @SuppressWarnings("unchecked")
        var checks = (java.util.Map<String, String>) resultado.get("checks");
        assertEquals("PASS", checks.get("decisao_m5"),
            "check decisao_m5 deve ser PASS. checks=" + checks);
    }

    @Test
    void checkRecursosEhPass() {
        var resultado = runner.verificar(RAIZ);
        @SuppressWarnings("unchecked")
        var checks = (java.util.Map<String, String>) resultado.get("checks");
        assertEquals("PASS", checks.get("recursos"),
            "check recursos deve ser PASS. checks=" + checks);
    }

    @Test
    void semBloqueadores() {
        var resultado = runner.verificar(RAIZ);
        @SuppressWarnings("unchecked")
        var bloqueadores = (java.util.List<String>) resultado.get("bloqueadores");
        assertTrue(bloqueadores.isEmpty(), "Não deve haver bloqueadores. bloqueadores=" + bloqueadores);
    }
}
