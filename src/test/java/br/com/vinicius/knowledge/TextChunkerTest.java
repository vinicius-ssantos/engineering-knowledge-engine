package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TextChunkerTest {

    @Test
    void linhaVaziaAoFinalNaoCausaExcecao() {
        var chunks = new TextChunker(3, 0).chunk("abc\n\n");
        assertFalse(chunks.isEmpty());
        assertEquals("abc", chunks.getFirst().content());
    }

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
        assertEquals(2000, TextChunker.MAX_CHARS_DEFAULT);
    }

    @Test
    void overlapProduziuConteudoCompartilhado() {
        // 3 chunks de ~20 chars: o segundo deve incluir parte do primeiro
        var chunker = new TextChunker(20, 5);
        var texto = "aaaa\nbbbb\ncccc\ndddd\neeee\nffff\ngggg";
        var chunks = chunker.chunk(texto);
        assertTrue(chunks.size() >= 2, "esperava >= 2 chunks com overlap");
        // O segundo chunk começa antes de onde o primeiro termina
        assertTrue(chunks.get(1).startLine() < chunks.get(0).endLine() + 1,
            "segundo chunk deve sobrepostar o primeiro: start=" + chunks.get(1).startLine() +
            " end1=" + chunks.get(0).endLine());
    }

    @Test
    void overlapZeroNaoSobrepoe() {
        var chunker = new TextChunker(20, 0);
        var texto = "aaaa\nbbbb\ncccc\ndddd\neeee\nffff";
        var chunks = chunker.chunk(texto);
        for (int i = 1; i < chunks.size(); i++) {
            assertEquals(chunks.get(i - 1).endLine() + 1, chunks.get(i).startLine(),
                "chunks sem overlap devem ser contiguos");
        }
    }

    @Test
    void overlapInvalidoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(20, 20));
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(20, -1));
    }
}
