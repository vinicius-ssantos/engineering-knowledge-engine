package br.com.vinicius.knowledge;

import java.util.*;
import java.util.function.Function;

/** Recuperação em memória, sem persistência ou autoridade operacional. */
final class RecuperacaoExperimental {
    record Fonte(String repositorio, String commit, String caminho, int inicio, int fim) {
        Fonte {
            Objects.requireNonNull(repositorio);
            Objects.requireNonNull(caminho);
            if (repositorio.isBlank() || caminho.isBlank() || !commit.matches("[a-f0-9]{40}") || inicio < 1 || fim < inicio)
                throw new IllegalArgumentException("Referência inválida");
        }
    }
    record Trecho(Fonte fonte, String texto) {}
    record Resultado(Fonte fonte, double score) {}
    private record Entrada(Fonte fonte, float[] vetor) {}
    private final Function<String,float[]> embedding;
    private final List<Entrada> entradas = new ArrayList<>();
    RecuperacaoExperimental(Function<String,float[]> embedding) {
        this.embedding = Objects.requireNonNull(embedding);
    }
    private float[] vetor(String texto) {
        if (texto == null || texto.isBlank()) throw new IllegalArgumentException("Texto vazio");
        float[] v = embedding.apply(texto).clone();
        if (v.length != 1024) throw new IllegalArgumentException("Dimensão inválida");
        double norma = 0;
        for (float x : v) {
            if (!Float.isFinite(x)) throw new IllegalArgumentException("Vetor inválido");
            norma += (double)x*x;
        }
        if (norma == 0) throw new IllegalArgumentException("Vetor nulo");
        double raiz = Math.sqrt(norma);
        for (int i=0;i<v.length;i++) v[i]=(float)(v[i]/raiz);
        return v;
    }
    void indexar(Trecho trecho, Set<String> autorizados) {
        if (!autorizados.contains(trecho.fonte().repositorio())) throw new SecurityException("Fonte não autorizada");
        if (entradas.size() >= 1000) throw new IllegalStateException("Limite experimental");
        if (entradas.stream().anyMatch(e -> e.fonte().equals(trecho.fonte()))) throw new IllegalArgumentException("Referência duplicada");
        entradas.add(new Entrada(trecho.fonte(), vetor(trecho.texto())));
    }
    List<Resultado> buscar(String consulta, Set<String> autorizados, int limite) {
        if (limite < 1 || limite > 20) throw new IllegalArgumentException("Limite inválido");
        if (autorizados.isEmpty()) return List.of();
        float[] q = vetor(consulta);
        return entradas.stream().filter(e -> autorizados.contains(e.fonte().repositorio()))
            .map(e -> { double s=0; for(int i=0;i<q.length;i++) s+=(double)q[i]*e.vetor()[i]; return new Resultado(e.fonte(),s); })
            .sorted(Comparator.comparingDouble(Resultado::score).reversed().thenComparing(r -> r.fonte().toString()))
            .limit(limite).toList();
    }
}
