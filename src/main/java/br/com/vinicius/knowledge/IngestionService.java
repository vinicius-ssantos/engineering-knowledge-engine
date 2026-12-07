package br.com.vinicius.knowledge;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Protótipo de ingestão em pgvector via Spring AI; sem API, sem integração operacional. */
@Service
@Profile("recuperacao-pgvector")
class IngestionService {

    private final JdbcTemplate jdbc;
    private final EmbeddingProbe embeddingProbe;

    IngestionService(JdbcTemplate jdbc, EmbeddingProbe embeddingProbe) {
        this.jdbc = jdbc;
        this.embeddingProbe = embeddingProbe;
    }

    void index(String repository, String commitSha, String path,
               int start, int end, String text, String modelDigest) {
        float[] vector = embeddingProbe.generate(text);
        jdbc.update(
            "INSERT INTO fonte_chunk " +
            "(repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo, embedding, modelo_digest) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?::vector, ?) " +
            "ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio, linha_fim) DO NOTHING",
            repository, commitSha, path, start, end, text, formatVector(vector), modelDigest
        );
    }

    static String formatVector(float[] v) {
        var sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i]);
        }
        return sb.append(']').toString();
    }
}
