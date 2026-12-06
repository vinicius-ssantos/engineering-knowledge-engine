package br.com.vinicius.knowledge;

import java.util.ArrayList;
import java.util.List;

/** Divide texto em chunks de tamanho máximo por contagem de caracteres, sem dependência de Spring. */
class TextChunker {

    record Chunk(int startLine, int endLine, String content) {}

    static final int MAX_CHARS_DEFAULT = 1400;

    private final int maxChars;

    TextChunker() {
        this(MAX_CHARS_DEFAULT);
    }

    TextChunker(int maxChars) {
        if (maxChars <= 0) throw new IllegalArgumentException("maxChars deve ser positivo");
        this.maxChars = maxChars;
    }

    List<Chunk> chunk(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        var lines = texto.split("\n", -1);
        var chunks = new ArrayList<Chunk>();
        var sb = new StringBuilder();
        int start = 0;
        for (int i = 0; i < lines.length; i++) {
            var line = lines[i];
            int cost = (sb.isEmpty() ? 0 : 1) + line.length();
            if (!sb.isEmpty() && sb.length() + cost > maxChars) {
                chunks.add(new Chunk(start + 1, i, sb.toString()));
                sb.setLength(0);
                start = i;
            }
            if (!sb.isEmpty()) sb.append('\n');
            // Linha maior que maxChars: trunca para caber no limite
            sb.append(line, 0, Math.min(line.length(), maxChars - sb.length()));
        }
        if (!sb.isEmpty()) {
            chunks.add(new Chunk(start + 1, lines.length, sb.toString()));
        }
        return chunks;
    }
}
