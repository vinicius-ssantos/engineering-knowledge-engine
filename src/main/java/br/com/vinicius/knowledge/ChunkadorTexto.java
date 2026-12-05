package br.com.vinicius.knowledge;

import java.util.ArrayList;
import java.util.List;

/** Divide texto em chunks de tamanho máximo por contagem de caracteres, sem dependência de Spring. */
class ChunkadorTexto {

    record Chunk(int linhaInicio, int linhaFim, String conteudo) {}

    static final int MAX_CHARS_PADRAO = 1400;

    private final int maxChars;

    ChunkadorTexto() {
        this(MAX_CHARS_PADRAO);
    }

    ChunkadorTexto(int maxChars) {
        if (maxChars <= 0) throw new IllegalArgumentException("maxChars deve ser positivo");
        this.maxChars = maxChars;
    }

    List<Chunk> chunkar(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        var linhas = texto.split("\n", -1);
        var chunks = new ArrayList<Chunk>();
        var sb = new StringBuilder();
        int inicio = 0;
        for (int i = 0; i < linhas.length; i++) {
            var linha = linhas[i];
            int custo = (sb.isEmpty() ? 0 : 1) + linha.length();
            if (!sb.isEmpty() && sb.length() + custo > maxChars) {
                chunks.add(new Chunk(inicio + 1, i, sb.toString()));
                sb.setLength(0);
                inicio = i;
            }
            if (!sb.isEmpty()) sb.append('\n');
            // Linha maior que maxChars: trunca para caber no limite
            sb.append(linha, 0, Math.min(linha.length(), maxChars - sb.length()));
        }
        if (!sb.isEmpty()) {
            chunks.add(new Chunk(inicio + 1, linhas.length, sb.toString()));
        }
        return chunks;
    }
}
