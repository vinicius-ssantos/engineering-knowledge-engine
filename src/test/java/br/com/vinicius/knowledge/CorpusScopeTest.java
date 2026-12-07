package br.com.vinicius.knowledge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CorpusScopeTest {
    @TempDir Path root;

    @Test
    void aceitaArquivoInternoERecusaTravessia() throws Exception {
        Path repo = Files.createDirectory(root.resolve("repo"));
        Path document = Files.writeString(repo.resolve("doc.md"), "conteúdo");
        assertEquals(document.toRealPath(), CorpusIngestionRunner.resolveScopedPath(root, "repo", "doc.md"));
        assertThrows(IOException.class, () -> CorpusIngestionRunner.resolveScopedPath(root, "repo", "../externo"));
        assertThrows(IOException.class, () -> CorpusIngestionRunner.resolveScopedPath(root, "..", "doc.md"));
        assertThrows(IOException.class, () -> CorpusIngestionRunner.resolveScopedPath(root, "repo", root.resolve("externo").toString()));
    }

    @Test
    void recusaLinkParaArquivoExternoQuandoSuportado() throws Exception {
        Path repo = Files.createDirectory(root.resolve("repo"));
        Path external = Files.writeString(root.resolve("externo.txt"), "externo");
        try {
            Files.createSymbolicLink(repo.resolve("link.txt"), external);
        } catch (UnsupportedOperationException | IOException | SecurityException e) {
            org.junit.jupiter.api.Assumptions.abort("Links simbólicos indisponíveis: " + e.getClass().getSimpleName());
        }
        assertThrows(IOException.class, () -> CorpusIngestionRunner.resolveScopedPath(root, "repo", "link.txt"));
    }
}
