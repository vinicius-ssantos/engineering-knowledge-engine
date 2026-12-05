package br.com.vinicius.knowledge;

import java.util.*;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Recuperação híbrida RRF (lexical FTS + vetorial pgvector); equivalente a recuperar_m2_hibrida.py + rrf_fusion. */
@Service
@Profile("recuperacao-pgvector")
class ServicoRecuperacaoHibrida {

    static final String DIGEST = "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d";
    static final int K_RRF_PADRAO = 60;

    enum Modo { LEXICAL, VETORIAL, HIBRIDA }

    record ResultadoHibrido(
        String repositorio, String commitSha, String caminho,
        int linhaInicio, int linhaFim, String conteudo, double score
    ) {}

    private final JdbcTemplate jdbc;
    private final SondaEmbedding sonda;

    ServicoRecuperacaoHibrida(JdbcTemplate jdbc, SondaEmbedding sonda) {
        this.jdbc = jdbc;
        this.sonda = sonda;
    }

    List<ResultadoHibrido> buscar(String consulta, String repositorio, Modo modo, int kRrf, int limite) {
        if (limite < 1 || limite > 20) throw new IllegalArgumentException("Limite fora do intervalo [1,20]");

        List<String> lexical = modo != Modo.VETORIAL
            ? buscarLexical(consulta, repositorio) : List.of();

        List<String> vetorial;
        if (modo != Modo.LEXICAL) {
            String vec = ServicoIngestao.formatarVetor(sonda.gerar(consulta));
            vetorial = buscarVetorial(vec, repositorio);
        } else {
            vetorial = List.of();
        }

        List<String> caminhos = switch (modo) {
            case LEXICAL  -> lexical.subList(0, Math.min(limite, lexical.size()));
            case VETORIAL -> vetorial.subList(0, Math.min(limite, vetorial.size()));
            case HIBRIDA  -> {
                var rrf = fusaoRRF(lexical, vetorial, kRrf);
                yield rrf.keySet().stream().limit(limite).toList();
            }
        };

        return buscarChunks(caminhos, repositorio);
    }

    private List<String> buscarLexical(String consulta, String repositorio) {
        return jdbc.queryForList(
            "SELECT DISTINCT caminho FROM fonte_chunk " +
            "WHERE repositorio = ? AND modelo_digest = ? " +
            "AND to_tsvector('portuguese', conteudo) @@ plainto_tsquery('portuguese', ?) " +
            "LIMIT 1000",
            String.class, repositorio, DIGEST, consulta
        );
    }

    private List<String> buscarVetorial(String vetor, String repositorio) {
        return jdbc.queryForList(
            "SELECT DISTINCT caminho FROM fonte_chunk " +
            "WHERE repositorio = ? AND modelo_digest = ? " +
            "ORDER BY embedding <=> ?::vector LIMIT 1000",
            String.class, repositorio, DIGEST, vetor
        );
    }

    /** RRF(d) = Σ 1/(k + rank(d)) para cada ranking que contém d, equivalente a rrf_fusion() em Python. */
    static LinkedHashMap<String, Double> fusaoRRF(List<String> lexical, List<String> vetorial, int k) {
        Map<String, Double> scores = new HashMap<>();
        for (int i = 0; i < lexical.size(); i++) {
            scores.merge(lexical.get(i), 1.0 / (k + i + 1), Double::sum);
        }
        for (int i = 0; i < vetorial.size(); i++) {
            scores.merge(vetorial.get(i), 1.0 / (k + i + 1), Double::sum);
        }
        return scores.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue,
                (a, b) -> a, LinkedHashMap::new
            ));
    }

    private List<ResultadoHibrido> buscarChunks(List<String> caminhos, String repositorio) {
        List<ResultadoHibrido> resultado = new ArrayList<>();
        for (String caminho : caminhos) {
            var rows = jdbc.query(
                "SELECT repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo " +
                "FROM fonte_chunk " +
                "WHERE repositorio = ? AND caminho = ? AND modelo_digest = ? " +
                "ORDER BY linha_inicio LIMIT 1",
                (rs, i) -> new ResultadoHibrido(
                    rs.getString("repositorio"), rs.getString("commit_sha"),
                    rs.getString("caminho"), rs.getInt("linha_inicio"),
                    rs.getInt("linha_fim"), rs.getString("conteudo"), 0.0
                ),
                repositorio, caminho, DIGEST
            );
            resultado.addAll(rows);
        }
        return resultado;
    }
}
