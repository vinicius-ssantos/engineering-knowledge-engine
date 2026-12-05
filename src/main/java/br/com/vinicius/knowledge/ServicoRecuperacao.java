package br.com.vinicius.knowledge;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Protótipo de recuperação vetorial via pgvector; sem API, sem integração operacional. */
@Service
@Profile("recuperacao-pgvector")
class ServicoRecuperacao {

    record Resultado(String repositorio, String commitSha, String caminho,
                     int inicio, int fim, double score) {}

    private final JdbcTemplate jdbc;
    private final SondaEmbedding sonda;

    ServicoRecuperacao(JdbcTemplate jdbc, SondaEmbedding sonda) {
        this.jdbc = jdbc;
        this.sonda = sonda;
    }

    List<Resultado> buscar(String consulta, int limite) {
        if (limite < 1 || limite > 20) throw new IllegalArgumentException("Limite invalido");
        String vetor = ServicoIngestao.formatarVetor(sonda.gerar(consulta));
        return jdbc.query(
            "SELECT repositorio, commit_sha, caminho, linha_inicio, linha_fim, " +
            "1 - (embedding <=> ?::vector) AS score " +
            "FROM fonte_chunk ORDER BY embedding <=> ?::vector LIMIT ?",
            (rs, i) -> new Resultado(
                rs.getString("repositorio"),
                rs.getString("commit_sha"),
                rs.getString("caminho"),
                rs.getInt("linha_inicio"),
                rs.getInt("linha_fim"),
                rs.getDouble("score")
            ),
            vetor, vetor, limite
        );
    }
}
