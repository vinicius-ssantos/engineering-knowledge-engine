package br.com.vinicius.knowledge;

/** Adaptador para o modelo e a dimensão congelados pelo manifesto v1. */
@FunctionalInterface
interface EmbeddingPort {
    float[] gerar(String texto);

    static float[] gerarValidado(EmbeddingPort provedor, String texto) {
        float[] vetor = provedor.gerar(texto);
        EmbeddingKeV1.validar(vetor);
        return vetor;
    }
}
