package br.com.vinicius.knowledge;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Protótipo de recuperação vetorial via pgvector; sem API, sem integração operacional. */
@Service
@Profile("recuperacao-pgvector")
class RetrievalService {

    record RetrievalResult(String repository, String commitSha, String path,
                           int start, int end, double score) {}

    @Value("${ke.modelo-digest:ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d}")
    private String modelDigest;

    private final JdbcTemplate jdbc;
    private final EmbeddingProbe embeddingProbe;

    RetrievalService(JdbcTemplate jdbc, EmbeddingProbe embeddingProbe) {
        this.jdbc = jdbc;
        this.embeddingProbe = embeddingProbe;
    }

    List<RetrievalResult> search(String query, int limit) {
        if (limit < 1 || limit > 20) throw new IllegalArgumentException("Limite invalido");
        String vector = IngestionService.formatVector(embeddingProbe.generate(query));
        return jdbc.query(
            "SELECT repositorio, commit_sha, caminho, linha_inicio, linha_fim, " +
            "1 - (embedding <=> ?::vector) AS score " +
            "FROM fonte_chunk WHERE modelo_digest = ? " +
            "ORDER BY embedding <=> ?::vector LIMIT ?",
            (rs, i) -> new RetrievalResult(
                rs.getString("repositorio"),
                rs.getString("commit_sha"),
                rs.getString("caminho"),
                rs.getInt("linha_inicio"),
                rs.getInt("linha_fim"),
                rs.getDouble("score")
            ),
            vector, modelDigest, vector, limit
        );
    }
}
