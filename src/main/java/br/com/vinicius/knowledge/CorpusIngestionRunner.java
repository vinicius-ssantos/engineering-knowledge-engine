package br.com.vinicius.knowledge;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Runner de ingestão de corpus: lê inventario-corpus.json, faz chunking e insere via IngestionService.
 * Ativado apenas com @Profile("ingestao-corpus"). Requer também @Profile("recuperacao-pgvector").
 */
@Component
@Profile("ingestao-corpus")
class CorpusIngestionRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CorpusIngestionRunner.class);

    private final IngestionService ingestionService;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${ke.pilot-dir:${user.home}/Documents/workspace}")
    private String pilotDir;

    @Value("${ke.inventario:#{null}}")
    private String inventoryPath;

    @Value("${ke.modelo-digest:ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d}")
    private String modelDigest;

    @Value("${ke.chunk-size:2000}")
    private int chunkSize;

    @Value("${ke.chunk-overlap:300}")
    private int chunkOverlap;

    CorpusIngestionRunner(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @Override
    public void run(String... args) throws IOException {
        Path inv = inventoryPath != null
            ? Path.of(inventoryPath)
            : Path.of(pilotDir, "engineering-knowledge-engine", "benchmark", "inventario-corpus.json");

        log.info("Inventario: {}", inv);
        JsonNode raiz = mapper.readTree(inv.toFile());
        JsonNode docs = raiz.get("documents");
        if (docs == null || !docs.isArray()) {
            log.warn("Inventario sem campo 'documents'");
            return;
        }

        var chunker = new TextChunker(chunkSize, chunkOverlap);
        int indexed = 0;
        int skipped = 0;
        for (JsonNode doc : docs) {
            String repo = doc.get("repository").asText();
            String commit = doc.get("commit").asText();
            String path = doc.get("path").asText();
            Path arquivo = resolveScopedPath(Path.of(pilotDir), repo, path);
            if (!Files.exists(arquivo)) {
                log.warn("Arquivo nao encontrado: {}", arquivo);
                skipped++;
                continue;
            }
            String conteudo = Files.readString(arquivo);
            for (var chunk : chunker.chunk(conteudo)) {
                ingestionService.index(repo, commit, path,
                    chunk.startLine(), chunk.endLine(), chunk.content(), modelDigest);
                indexed++;
            }
        }
        log.info("Ingestao concluida: {} chunks indexados, {} documentos pulados", indexed, skipped);
    }

    static Path resolveScopedPath(Path pilotDir, String repo, String path) throws IOException {
        Path base = pilotDir.toRealPath();
        Path repoRel = Path.of(repo);
        Path arquivoRel = Path.of(path);
        if (repoRel.isAbsolute() || repoRel.getNameCount() != 1 || repo.equals(".") || repo.equals("..")
                || arquivoRel.isAbsolute() || arquivoRel.normalize().startsWith("..")) {
            throw new IOException("Caminho fora do escopo declarado no inventário");
        }
        Path repoRoot = base.resolve(repoRel).toRealPath();
        if (!repoRoot.startsWith(base)) throw new IOException("Repositório fora do workspace autorizado");
        Path arquivo = repoRoot.resolve(arquivoRel).normalize();
        if (!Files.exists(arquivo)) return arquivo;
        Path real = arquivo.toRealPath();
        if (!real.startsWith(repoRoot)) throw new IOException("Arquivo fora do repositório autorizado");
        return real;
    }
}
