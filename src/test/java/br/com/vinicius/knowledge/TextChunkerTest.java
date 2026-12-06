package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TextChunkerTest {

    private final TextChunker c = new TextChunker(20);

    @Test
    void textoVazioRetornaLista() {
        assertTrue(new TextChunker().chunk("").isEmpty());
        assertTrue(new TextChunker().chunk(null).isEmpty());
        assertTrue(new TextChunker().chunk("   ").isEmpty());
    }

    @Test
    void textoMenorQueMaxGeraUmChunk() {
        var chunks = c.chunk("linha1\nlinha2");
        assertEquals(1, chunks.size());
        assertEquals(1, chunks.getFirst().startLine());
        assertEquals(2, chunks.getFirst().endLine());
    }

    @Test
    void textoGrandeGeraMultiplosChunks() {
        // 3 linhas de 8 chars cada = 24 > maxChars 20
        var chunks = c.chunk("12345678\n12345678\n12345678");
        assertTrue(chunks.size() >= 2, "esperava >= 2 chunks, obteve " + chunks.size());
    }

    @Test
    void chunkNaoUltrapassaMaxChars() {
        var texto = "a".repeat(50) + "\n" + "b".repeat(50) + "\n" + "c".repeat(50);
        for (var chunk : new TextChunker(30).chunk(texto)) {
            assertTrue(chunk.content().length() <= 30,
                "chunk com " + chunk.content().length() + " > 30");
        }
    }

    @Test
    void linhasNumeradasComecamEm1() {
        var chunks = new TextChunker(100).chunk("linha1\nlinha2\nlinha3");
        assertEquals(1, chunks.getFirst().startLine());
    }

    @Test
    void linhaFinisEstaCertaParaUmChunk() {
        var chunks = new TextChunker(100).chunk("a\nb\nc");
        assertEquals(3, chunks.getFirst().endLine());
    }

    @Test
    void maxCharsZeroLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(0));
    }

    @Test
    void maxCharsPadraoEsperado() {
        assertEquals(TextChunker.MAX_CHARS_DEFAULT, 1400);
    }
}
