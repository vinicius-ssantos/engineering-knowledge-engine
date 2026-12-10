package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServicoRecuperacaoHibridaTest {
    @Test void fusaoCombinaRankingsEDesempataPorIdentidade() {
        var r=ServicoRecuperacaoHibrida.fusaoRRF(List.of("b","a","c"),List.of("a","b","d"),60);
        assertEquals(List.of("a","b","c","d"),List.copyOf(r.keySet()));
        assertEquals(1.0/61+1.0/62,r.get("a"),1e-12);
        assertEquals(r.get("a"),r.get("b"));
        assertTrue(r.get("a")>r.get("c"));
    }
    @Test void duplicataNaoInflaScore() {
        var r=ServicoRecuperacaoHibrida.fusaoRRF(List.of("a","a","b"),List.<String>of(),60);
        assertEquals(1.0/61,r.get("a"),1e-12);
        assertEquals(1.0/62,r.get("b"),1e-12);
    }
    @Test void vazioEKInvalido() {
        assertTrue(ServicoRecuperacaoHibrida.fusaoRRF(List.<String>of(),List.<String>of(),60).isEmpty());
        assertThrows(IllegalArgumentException.class,()->ServicoRecuperacaoHibrida.fusaoRRF(List.of("a"),List.of("b"),0));
    }
    @Test void vetoresInvalidos() {
        assertThrows(IllegalArgumentException.class,()->EmbeddingKeV1.validar(new float[1024]));
        assertThrows(IllegalArgumentException.class,()->EmbeddingKeV1.validar(new float[1]));
        float[] v=new float[1024]; v[0]=Float.NaN;
        assertThrows(IllegalArgumentException.class,()->EmbeddingKeV1.validar(v));
    }
}
