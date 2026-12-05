package br.com.vinicius.knowledge;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Protótipo de ingestão em pgvector via Spring AI; sem API, sem integração operacional. */
@Service
@Profile("recuperacao-pgvector")
class ServicoIngestao {

    private final JdbcTemplate jdbc;
    private final SondaEmbedding sonda;

    ServicoIngestao(JdbcTemplate jdbc, SondaEmbedding sonda) {
        this.jdbc = jdbc;
        this.sonda = sonda;
    }

    void indexar(String repositorio, String commitSha, String caminho,
                 int inicio, int fim, String texto, String modeloDigest) {
        float[] vetor = sonda.gerar(texto);
        jdbc.update(
            "INSERT INTO fonte_chunk " +
            "(repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo, embedding, modelo_digest) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?::vector, ?) " +
            "ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio, linha_fim) DO NOTHING",
            repositorio, commitSha, caminho, inicio, fim, texto, formatarVetor(vetor), modeloDigest
        );
    }

    static String formatarVetor(float[] v) {
        var sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i]);
        }
        return sb.append(']').toString();
    }
}
