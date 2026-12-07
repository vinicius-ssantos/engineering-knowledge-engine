package br.com.vinicius.knowledge;

import java.util.*;
import java.util.function.Function;

/** Recuperação em memória, sem persistência ou autoridade operacional. */
final class ExperimentalRetrieval {
    record Source(String repository, String commit, String path, int start, int end) {
        Source {
            Objects.requireNonNull(repository);
            Objects.requireNonNull(path);
            if (repository.isBlank() || path.isBlank() || !commit.matches("[a-f0-9]{40}") || start < 1 || end < start)
                throw new IllegalArgumentException("Referência inválida");
        }
    }
    record Passage(Source source, String text) {}
    record SearchResult(Source source, double score) {}
    private record Entry(Source source, float[] vector) {}
    private final Function<String,float[]> embedding;
    private final List<Entry> entries = new ArrayList<>();
    ExperimentalRetrieval(Function<String,float[]> embedding) {
        this.embedding = Objects.requireNonNull(embedding);
    }
    private float[] vectorize(String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Texto vazio");
        float[] v = embedding.apply(text).clone();
        if (v.length != 1024) throw new IllegalArgumentException("Dimensão inválida");
        double norm = 0;
        for (float x : v) {
            if (!Float.isFinite(x)) throw new IllegalArgumentException("Vetor inválido");
            norm += (double)x*x;
        }
        if (norm == 0) throw new IllegalArgumentException("Vetor nulo");
        double root = Math.sqrt(norm);
        for (int i=0;i<v.length;i++) v[i]=(float)(v[i]/root);
        return v;
    }
    void index(Passage passage, Set<String> authorized) {
        if (!authorized.contains(passage.source().repository())) throw new SecurityException("Fonte não autorizada");
        if (entries.size() >= 1000) throw new IllegalStateException("Limite experimental");
        if (entries.stream().anyMatch(e -> e.source().equals(passage.source()))) throw new IllegalArgumentException("Referência duplicada");
        entries.add(new Entry(passage.source(), vectorize(passage.text())));
    }
    List<SearchResult> search(String query, Set<String> authorized, int limit) {
        if (limit < 1 || limit > 20) throw new IllegalArgumentException("Limite inválido");
        if (authorized.isEmpty()) return List.of();
        float[] q = vectorize(query);
        return entries.stream().filter(e -> authorized.contains(e.source().repository()))
            .map(e -> { double s=0; for(int i=0;i<q.length;i++) s+=(double)q[i]*e.vector()[i]; return new SearchResult(e.source(),s); })
            .sorted(Comparator.comparingDouble(SearchResult::score).reversed().thenComparing(r -> r.source().toString()))
            .limit(limit).toList();
    }
}
