package br.com.vinicius.knowledge;

import java.util.ArrayList;
import java.util.List;

/** Divide texto em chunks com sobreposição configurável; sem dependência de Spring. */
class TextChunker {

    record Chunk(int startLine, int endLine, String content) {}

    static final int MAX_CHARS_DEFAULT = 2000;
    static final int OVERLAP_DEFAULT = 300;

    private final int maxChars;
    private final int overlapChars;

    TextChunker() {
        this(MAX_CHARS_DEFAULT, OVERLAP_DEFAULT);
    }

    TextChunker(int maxChars) {
        this(maxChars, Math.min(OVERLAP_DEFAULT, maxChars / 5));
    }

    TextChunker(int maxChars, int overlapChars) {
        if (maxChars <= 0) throw new IllegalArgumentException("maxChars deve ser positivo");
        if (overlapChars < 0 || overlapChars >= maxChars)
            throw new IllegalArgumentException("overlapChars deve estar em [0, maxChars)");
        this.maxChars = maxChars;
        this.overlapChars = overlapChars;
    }

    List<Chunk> chunk(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        var lines = texto.split("\n", -1);
        var chunks = new ArrayList<Chunk>();
        int start = 0;

        while (start < lines.length) {
            var sb = new StringBuilder();
            int end = start;

            for (int i = start; i < lines.length; i++) {
                var line = lines[i];
                int addLen = (sb.isEmpty() ? 0 : 1) + line.length();
                if (!sb.isEmpty() && sb.length() + addLen > maxChars) break;
                if (!sb.isEmpty()) sb.append('\n');
                sb.append(line, 0, Math.min(line.length(), maxChars - sb.length()));
                end = i + 1;
            }

            if (end == start) {
                // Single line > maxChars: truncate to fit
                sb.append(lines[start], 0, maxChars);
                end = start + 1;
            }

            chunks.add(new Chunk(start + 1, end, sb.toString()));

            if (end >= lines.length || overlapChars == 0) {
                start = end;
                continue;
            }

            // Find the overlap start: walk backwards from end-1 until we accumulate >= overlapChars
            int overlapTotal = 0;
            int nextStart = end;
            for (int i = end - 1; i > start; i--) {
                overlapTotal += lines[i].length() + 1;
                nextStart = i;
                if (overlapTotal >= overlapChars) break;
            }
            start = nextStart;
        }

        return chunks;
    }
}
