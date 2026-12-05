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
 * Runner de ingestão de corpus: lê inventario-corpus.json, faz chunking e insere via ServicoIngestao.
 * Ativado apenas com @Profile("ingestao-corpus"). Requer também @Profile("recuperacao-pgvector").
 */
@Component
@Profile("ingestao-corpus")
class IngestaoCorpusRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(IngestaoCorpusRunner.class);

    private final ServicoIngestao servicoIngestao;
    private final ChunkadorTexto chunkador = new ChunkadorTexto();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${ke.pilot-dir:${user.home}/Documents/workspace}")
    private String pilotDir;

    @Value("${ke.inventario:#{null}}")
    private String inventarioPath;

    @Value("${ke.modelo-digest:ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d}")
    private String modeloDigest;

    IngestaoCorpusRunner(ServicoIngestao servicoIngestao) {
        this.servicoIngestao = servicoIngestao;
    }

    @Override
    public void run(String... args) throws IOException {
        Path inv = inventarioPath != null
            ? Path.of(inventarioPath)
            : Path.of(pilotDir, "engineering-knowledge-engine", "benchmark", "inventario-corpus.json");

        log.info("Inventario: {}", inv);
        JsonNode raiz = mapper.readTree(inv.toFile());
        JsonNode docs = raiz.get("documents");
        if (docs == null || !docs.isArray()) {
            log.warn("Inventario sem campo 'documents'");
            return;
        }

        int indexados = 0;
        int pulados = 0;
        for (JsonNode doc : docs) {
            String repo = doc.get("repository").asText();
            String commit = doc.get("commit").asText();
            String caminho = doc.get("path").asText();
            Path arquivo = Path.of(pilotDir, repo, caminho);
            if (!Files.exists(arquivo)) {
                log.warn("Arquivo nao encontrado: {}", arquivo);
                pulados++;
                continue;
            }
            String conteudo = Files.readString(arquivo);
            for (var chunk : chunkador.chunkar(conteudo)) {
                servicoIngestao.indexar(repo, commit, caminho,
                    chunk.linhaInicio(), chunk.linhaFim(), chunk.conteudo(), modeloDigest);
                indexados++;
            }
        }
        log.info("Ingestao concluida: {} chunks indexados, {} documentos pulados", indexados, pulados);
    }
}
