package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.util.*;

/** Formato canônico interno v1. O hash do manifesto identifica a geração; cada trecho tem sua entrada. */
final class ManifestoKe {
    record Trecho(String caminho, int inicio, int fim, String conteudo) {
        Trecho {
            EscopoKe.validarCaminho(caminho);
            if (inicio < 1 || fim < inicio || conteudo == null || conteudo.isBlank())
                throw new IllegalArgumentException("trecho invalido");
        }
        String hash() { return HashesKe.sha256(conteudo); }
        String entrada() { return ManifestoKe.entrada(caminho,inicio,fim,hash()); }
    }
    private ManifestoKe() {}
    static String cabecalho(String repo, String sha) {
        EscopoKe.validarRepo(repo);
        EscopoKe.validarSha(sha);
        return "KE-SNAPSHOT-1\n" + repo + "\n" + sha + "\n" + EmbeddingKeV1.DIGEST + "\n"
            + ServicoRecuperacaoHibrida.TRANSFORMACAO + "\n";
    }
    static String entrada(String caminho, int inicio, int fim, String hash) {
        EscopoKe.validarCaminho(caminho);
        if (inicio < 1 || fim < inicio || !EscopoKe.hashValido(hash))
            throw new IllegalArgumentException("entrada invalida");
        return Base64.getUrlEncoder().withoutPadding().encodeToString(caminho.getBytes(StandardCharsets.UTF_8))
            + ":" + inicio + ":" + fim + ":" + hash;
    }
    static String gerar(String repo, String sha, List<Trecho> trechos) {
        if (trechos.isEmpty() || trechos.size() > 512) throw new IllegalArgumentException("quantidade invalida");
        var entradas = new TreeSet<String>();
        for (Trecho t : trechos)
            if (!entradas.add(t.entrada())) throw new IllegalArgumentException("trecho duplicado");
        return cabecalho(repo,sha) + String.join("\n", entradas) + "\n";
    }
    static Set<String> verificar(EscopoKe e, String manifesto, int total) {
        if (manifesto == null || manifesto.length() > 512_000 || total < 1 || total > 512 ||
            !HashesKe.sha256(manifesto).equals(e.geracao())) throw new ServicoRecuperacaoHibrida.SnapshotIndisponivel();
        String prefixo = cabecalho(e.repositorio(),e.commitSha());
        if (!manifesto.startsWith(prefixo) || !manifesto.endsWith("\n"))
            throw new ServicoRecuperacaoHibrida.SnapshotIndisponivel();
        String corpo = manifesto.substring(prefixo.length(),manifesto.length()-1);
        List<String> linhas = Arrays.asList(corpo.split("\n",-1));
        var entradas = new TreeSet<>(linhas);
        if (linhas.size() != total || entradas.size() != total || entradas.contains("") ||
            !linhas.equals(List.copyOf(entradas))) throw new ServicoRecuperacaoHibrida.SnapshotIndisponivel();
        return Set.copyOf(entradas);
    }
}
