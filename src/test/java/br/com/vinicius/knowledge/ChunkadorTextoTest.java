package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChunkadorTextoTest {

    private final ChunkadorTexto c = new ChunkadorTexto(20);

    @Test
    void textoVazioRetornaLista() {
        assertTrue(new ChunkadorTexto().chunkar("").isEmpty());
        assertTrue(new ChunkadorTexto().chunkar(null).isEmpty());
        assertTrue(new ChunkadorTexto().chunkar("   ").isEmpty());
    }

    @Test
    void textoMenorQueMaxGeraUmChunk() {
        var chunks = c.chunkar("linha1\nlinha2");
        assertEquals(1, chunks.size());
        assertEquals(1, chunks.getFirst().linhaInicio());
        assertEquals(2, chunks.getFirst().linhaFim());
    }

    @Test
    void textoGrandeGeraMultiplosChunks() {
        // 3 linhas de 8 chars cada = 24 > maxChars 20
        var chunks = c.chunkar("12345678\n12345678\n12345678");
        assertTrue(chunks.size() >= 2, "esperava >= 2 chunks, obteve " + chunks.size());
    }

    @Test
    void chunkNaoUltrapassaMaxChars() {
        var texto = "a".repeat(50) + "\n" + "b".repeat(50) + "\n" + "c".repeat(50);
        for (var chunk : new ChunkadorTexto(30).chunkar(texto)) {
            assertTrue(chunk.conteudo().length() <= 30,
                "chunk com " + chunk.conteudo().length() + " > 30");
        }
    }

    @Test
    void linhasNumeradasComecamEm1(  ) {
        var chunks = new ChunkadorTexto(100).chunkar("linha1\nlinha2\nlinha3");
        assertEquals(1, chunks.getFirst().linhaInicio());
    }

    @Test
    void linhaFinisEstaCertaParaUmChunk() {
        var chunks = new ChunkadorTexto(100).chunkar("a\nb\nc");
        assertEquals(3, chunks.getFirst().linhaFim());
    }

    @Test
    void maxCharsZeroLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new ChunkadorTexto(0));
    }

    @Test
    void maxCharsPadraoEsperado() {
        assertEquals(ChunkadorTexto.MAX_CHARS_PADRAO, 1400);
    }
}
