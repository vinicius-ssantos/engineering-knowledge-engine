package br.com.vinicius.knowledge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class IngestaoCorpusRunnerTest {
    @TempDir Path repo;
    String sha;

    String git(String... args) throws Exception {
        var cmd=new ArrayList<>(List.of("git","-C",repo.toString()));
        cmd.addAll(List.of(args));
        var p=new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String s=new String(p.getInputStream().readAllBytes(),StandardCharsets.UTF_8);
        assertEquals(0,p.waitFor(),s);
        return s.strip();
    }
    @BeforeEach void preparar() throws Exception {
        git("init","-q"); git("config","user.name","Fixture KE"); git("config","user.email","fixture@example.invalid");
        git("config","core.autocrlf","false"); git("remote","add","origin","https://github.com/owner/repo.git");
        Files.writeString(repo.resolve("a.md"),"linha inicial\r\nconteudo relevante\r\n");
        Files.writeString(repo.resolve("b.md"),"token: ghp_"+"A".repeat(36));
        git("add","a.md","b.md");
        String blob=git("hash-object","-w","a.md");
        git("update-index","--add","--cacheinfo","120000,"+blob+",link.md");
        git("commit","-qm","fixture");
        sha=git("rev-parse","HEAD");
    }
    @Test void leBlobDoCommitNaoWorkspace() throws Exception {
        Files.writeString(repo.resolve("a.md"),"alterado no workspace");
        var leitor=new LeitorGitKe(repo,"owner/repo",sha);
        String texto=leitor.ler(sha,"a.md");
        assertEquals("linha inicial\r\nconteudo relevante\r\n",texto);
        var trechos=LeitorGitKe.dividir("a.md",texto);
        assertEquals(1,trechos.size());
        assertEquals(1,trechos.getFirst().inicio()); assertEquals(2,trechos.getFirst().fim());
        assertEquals(HashesKe.sha256(texto),trechos.getFirst().hash());
    }
    @Test void rejeitaTraversalSymlinkSegredoERepoDivergente() throws Exception {
        var leitor=new LeitorGitKe(repo,"owner/repo",sha);
        for(String p:List.of("../a.md","/a.md","link.md","b.md"))
            assertThrows(IllegalArgumentException.class,()->leitor.ler(sha,p),p);
        assertThrows(IllegalArgumentException.class,()->new LeitorGitKe(repo,"other/repo",sha));
        assertThrows(IllegalArgumentException.class,()->new LeitorGitKe(repo,"owner/repo","main"));
        assertThrows(IOException.class,()->new LeitorGitKe(repo,"owner/repo","a".repeat(40)));
    }
    @Test void chunkNaoTruncaLinhaLonga() {
        assertThrows(IllegalArgumentException.class,()->LeitorGitKe.dividir("a.md","x".repeat(1401)));
        String texto="a".repeat(1000)+"\n"+"b".repeat(1000)+"\n";
        var chunks=LeitorGitKe.dividir("a.md",texto);
        assertEquals(2,chunks.size());
        assertEquals(texto,chunks.get(0).conteudo()+chunks.get(1).conteudo());
    }
    @Test void manifestoFixaIdentidadesERevisao() throws Exception {
        var leitor=new LeitorGitKe(repo,"owner/repo",sha);
        var trechos=LeitorGitKe.dividir("a.md",leitor.ler(sha,"a.md"));
        String m=ManifestoKe.gerar("owner/repo",sha,trechos);
        var e=new EscopoKe("owner/repo",sha,HashesKe.sha256(m));
        assertEquals(Set.of(trechos.getFirst().entrada()),ManifestoKe.verificar(e,m,1));
        assertThrows(ServicoRecuperacaoHibrida.SnapshotIndisponivel.class,()->ManifestoKe.verificar(e,m+"x",1));
    }
}
