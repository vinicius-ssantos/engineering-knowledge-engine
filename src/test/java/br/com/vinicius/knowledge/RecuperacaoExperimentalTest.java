package br.com.vinicius.knowledge;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecuperacaoExperimentalTest {
    private final RecuperacaoExperimental motor = new RecuperacaoExperimental(t -> {
        float[] v=new float[1024]; v[t.equals("java")?0:1]=1; return v;
    });
    private RecuperacaoExperimental.Trecho trecho(String repo,String texto) {
        return new RecuperacaoExperimental.Trecho(new RecuperacaoExperimental.Fonte(repo,"a".repeat(40),"docs/a.md",1,2),texto);
    }
    @Test void ordenaEFiltraRevogacao() {
        motor.indexar(trecho("a","java"),Set.of("a"));
        motor.indexar(trecho("b","python"),Set.of("b"));
        assertEquals("a",motor.buscar("java",Set.of("a","b"),2).getFirst().fonte().repositorio());
        assertEquals("b",motor.buscar("java",Set.of("b"),2).getFirst().fonte().repositorio());
        assertTrue(motor.buscar("java",Set.of(),2).isEmpty());
    }
    @Test void recusaIngestaoNaoAutorizada() {
        assertThrows(SecurityException.class,()->motor.indexar(trecho("a","java"),Set.of()));
    }
    @Test void recusaDuplicataELimite() {
        motor.indexar(trecho("a","java"),Set.of("a"));
        assertThrows(IllegalArgumentException.class,()->motor.indexar(trecho("a","java"),Set.of("a")));
        assertThrows(IllegalArgumentException.class,()->motor.buscar("java",Set.of("a"),21));
    }
    @Test void recusaDimensaoInvalida() {
        var ruim=new RecuperacaoExperimental(t->new float[2]);
        assertThrows(IllegalArgumentException.class,()->ruim.indexar(trecho("a","java"),Set.of("a")));
    }
}
