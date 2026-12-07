package br.com.vinicius.knowledge;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExperimentalRetrievalTest {
    private final ExperimentalRetrieval motor = new ExperimentalRetrieval(t -> {
        float[] v=new float[1024]; v[t.equals("java")?0:1]=1; return v;
    });
    private ExperimentalRetrieval.Passage passage(String repo, String texto) {
        return new ExperimentalRetrieval.Passage(new ExperimentalRetrieval.Source(repo,"a".repeat(40),"docs/a.md",1,2),texto);
    }
    @Test void ordenaEFiltraRevogacao() {
        motor.index(passage("a","java"),Set.of("a"));
        motor.index(passage("b","python"),Set.of("b"));
        assertEquals("a",motor.search("java",Set.of("a","b"),2).getFirst().source().repository());
        assertEquals("b",motor.search("java",Set.of("b"),2).getFirst().source().repository());
        assertTrue(motor.search("java",Set.of(),2).isEmpty());
    }
    @Test void recusaIngestaoNaoAutorizada() {
        assertThrows(SecurityException.class,()->motor.index(passage("a","java"),Set.of()));
    }
    @Test void recusaDuplicataELimite() {
        motor.index(passage("a","java"),Set.of("a"));
        assertThrows(IllegalArgumentException.class,()->motor.index(passage("a","java"),Set.of("a")));
        assertThrows(IllegalArgumentException.class,()->motor.search("java",Set.of("a"),21));
    }
    @Test void recusaDimensaoInvalida() {
        var ruim=new ExperimentalRetrieval(t->new float[2]);
        assertThrows(IllegalArgumentException.class,()->ruim.index(passage("a","java"),Set.of("a")));
    }
}
