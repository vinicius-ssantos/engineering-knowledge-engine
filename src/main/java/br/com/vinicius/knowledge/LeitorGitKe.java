package br.com.vinicius.knowledge;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

/** Apenas leitura de objetos Git, sem checkout, hooks, rede ou execução de fontes. */
final class LeitorGitKe {
    static final int MAX_BLOB = 65_536;
    private final Path raiz;
    private final String revisao;

    LeitorGitKe(Path raiz, String repo, String commit) throws IOException {
        EscopoKe.validarRepo(repo);
        EscopoKe.validarSha(commit);
        if (!raiz.isAbsolute()) throw new IllegalArgumentException("raiz absoluta obrigatoria");
        this.raiz = raiz.toRealPath();
        this.revisao = commit;
        if (!Path.of(texto(git(4096,"rev-parse","--show-toplevel")).strip()).toRealPath().equals(this.raiz))
            throw new IllegalArgumentException("raiz Git inesperada");
        String remote = texto(git(4096,"config","--local","--get","remote.origin.url")).strip();
        if (!Set.of("https://github.com/"+repo,"https://github.com/"+repo+".git",
                    "git@github.com:"+repo,"git@github.com:"+repo+".git").contains(remote))
            throw new IllegalArgumentException("origem Git nao corresponde ao repo autorizado");
        if (!"commit".equals(texto(git(128,"cat-file","-t",commit)).strip()) ||
            !commit.equals(texto(git(128,"rev-parse","--verify",commit+"^{commit}")).strip()))
            throw new IllegalArgumentException("revisao Git invalida");
    }

    String ler(String commit, String caminho) throws IOException {
        EscopoKe.validarSha(commit);
        if (!revisao.equals(commit)) throw new IllegalArgumentException("revisao fora do escopo");
        EscopoKe.validarCaminho(caminho);
        String lc = caminho.toLowerCase(Locale.ROOT);
        if (!lc.matches(".*\\.(md|txt|java|json|yaml|yml|xml)$") ||
            lc.contains("/.") || lc.startsWith(".") ||
            lc.matches(".*(?:secret|credential|password|private[-_]?key).*"))
            throw new IllegalArgumentException("fonte nao elegivel");
        String linha = texto(git(4096,"ls-tree","-z","--full-tree",commit,"--",caminho));
        int tab = linha.indexOf('\t');
        if (tab < 0 || !linha.substring(tab+1).equals(caminho+"\0"))
            throw new IllegalArgumentException("objeto Git ausente ou ambiguo");
        String[] meta = linha.substring(0,tab).split(" ");
        if (meta.length != 3 || !Set.of("100644","100755").contains(meta[0]) ||
            !"blob".equals(meta[1]) || !meta[2].matches("[0-9a-f]{40}"))
            throw new IllegalArgumentException("somente blob regular");
        int tamanho = Integer.parseInt(texto(git(128,"cat-file","-s",meta[2])).strip());
        if (tamanho <= 0 || tamanho > MAX_BLOB) throw new IllegalArgumentException("blob fora do limite");
        byte[] bytes = git(MAX_BLOB,"cat-file","blob",meta[2]);
        if (bytes.length != tamanho) throw new IllegalArgumentException("tamanho divergente");
        String s = texto(bytes);
        if (s.isBlank() || s.indexOf('\0') >= 0 || FiltroSegredos.temSegredo(s) ||
            s.startsWith("version https://git-lfs.github.com/spec/"))
            throw new IllegalArgumentException("conteudo nao elegivel");
        return s;
    }

    private byte[] git(int max, String... args) throws IOException {
        List<String> comando = new ArrayList<>(List.of("git","--no-replace-objects","--literal-pathspecs","-C",raiz.toString()));
        comando.addAll(List.of(args));
        ProcessBuilder pb = new ProcessBuilder(comando).redirectError(ProcessBuilder.Redirect.DISCARD);
        pb.environment().keySet().removeIf(k -> k.toUpperCase(Locale.ROOT).startsWith("GIT_"));
        pb.environment().put("GIT_NO_REPLACE_OBJECTS","1");
        pb.environment().put("GIT_TERMINAL_PROMPT","0");
        pb.environment().put("GIT_OPTIONAL_LOCKS","0");
        Process p = pb.start();
        FutureTask<byte[]> tarefa = new FutureTask<>(() -> {
            try (var in = p.getInputStream()) { return in.readNBytes(max+1); }
        });
        Thread.ofVirtual().start(tarefa);
        try {
            byte[] bytes = tarefa.get(5,TimeUnit.SECONDS);
            if (bytes.length > max || !p.waitFor(5,TimeUnit.SECONDS) || p.exitValue() != 0)
                throw new IOException("leitura Git recusada");
            return bytes;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("leitura Git interrompida");
        } catch (ExecutionException | TimeoutException e) {
            throw new IOException("leitura Git falhou");
        } finally {
            if (p.isAlive()) p.destroyForcibly();
            tarefa.cancel(true);
        }
    }

    static String texto(byte[] bytes) throws CharacterCodingException {
        return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
    }

    /** Não corta linhas e preserva bytes UTF-8/CRLF; fontes não representáveis são recusadas. */
    static List<ManifestoKe.Trecho> dividir(String path, String texto) {
        List<ManifestoKe.Trecho> chunks = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        int inicio = 1, linha = 1, offset = 0;
        while (offset < texto.length()) {
            int lf = texto.indexOf('\n',offset);
            int fim = lf < 0 ? texto.length() : lf+1;
            String parte = texto.substring(offset,fim);
            if (parte.length() > 1400) throw new IllegalArgumentException("linha longa nao representavel");
            if (!atual.isEmpty() && atual.length()+parte.length() > 1400) {
                if (!atual.toString().isBlank()) chunks.add(new ManifestoKe.Trecho(path,inicio,linha-1,atual.toString()));
                atual.setLength(0);
                inicio = linha;
            }
            atual.append(parte);
            offset=fim;
            linha++;
        }
        if (!atual.toString().isBlank()) chunks.add(new ManifestoKe.Trecho(path,inicio,linha-1,atual.toString()));
        if (chunks.isEmpty()) throw new IllegalArgumentException("sem trechos");
        return List.copyOf(chunks);
    }
}
