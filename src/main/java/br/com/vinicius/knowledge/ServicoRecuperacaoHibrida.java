package br.com.vinicius.knowledge;

import br.com.vinicius.knowledge.MetricasRecuperacao.Etapa;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Recuperação v1 por identidade de trecho e snapshot exato, sem consultar índice legado. */
@Service
@Profile("recuperacao-pgvector & contexto-api")
class ServicoRecuperacaoHibrida {
    static final String DIGEST = EmbeddingKeV1.DIGEST;
    static final int K_RRF_PADRAO = 60;
    static final int MAX_CANDIDATOS = 1000;
    static final String TRANSFORMACAO = "git-text-v1";
    enum Modo { LEXICAL, VETORIAL, HIBRIDA }

    static class SnapshotIndisponivel extends RuntimeException {
        SnapshotIndisponivel() { super("snapshot nao verificavel"); }
    }

    record ResultadoHibrido(String repositorio, String commitSha, String geracao, String caminho,
        int linhaInicio, int linhaFim, String conteudo, String conteudoHash,
        String modeloDigest, String transformacao, double score) {}
    // O filtro SQL fixa uma geração. A restrição UNIQUE identifica o trecho dentro dela.
    private record Chave(String caminho, int inicio, int fim) implements Comparable<Chave> {
        private static final Comparator<Chave> ORDEM = Comparator.comparing(Chave::caminho)
            .thenComparingInt(Chave::inicio).thenComparingInt(Chave::fim);

        @Override
        public int compareTo(Chave outra) { return ORDEM.compare(this, outra); }
    }
    private record Candidato(Chave id, ResultadoHibrido resultado) {}
    private record Snapshot(String manifesto, int total) {}

    private final JdbcTemplate jdbc;
    private final EmbeddingPort embedding;
    private final MetricasRecuperacao metricas;

    ServicoRecuperacaoHibrida(JdbcTemplate jdbc, EmbeddingPort embedding, MetricasRecuperacao metricas) {
        this.jdbc = jdbc;
        this.embedding = embedding;
        this.metricas = metricas;
    }

    static void validarConsulta(String consulta, Modo modo, int k, int limite) {
        if (consulta == null || consulta.isBlank() || consulta.getBytes(StandardCharsets.UTF_8).length > 4096 ||
            consulta.indexOf('\0') >= 0 || modo == null || k < 1 || k > 1000 || limite < 1 || limite > 10)
            throw new IllegalArgumentException("consulta invalida");
    }

    Set<String> verificarSnapshot(EscopoKe e) {
        var rows = jdbc.query("""
            SELECT manifesto, total_chunks FROM ke_snapshot_v1
            WHERE geracao = ? AND repositorio = ? AND commit_sha = ?
              AND modelo_digest = ? AND transformacao = ?
            """, (rs,i) -> new Snapshot(rs.getString("manifesto"),rs.getInt("total_chunks")),
            e.geracao(), e.repositorio(), e.commitSha(), DIGEST, TRANSFORMACAO);
        if (rows.size() != 1 || !HashesKe.sha256(rows.getFirst().manifesto()).equals(e.geracao()))
            throw new SnapshotIndisponivel();
        Long n = jdbc.queryForObject("SELECT count(*) FROM ke_chunk_v1 WHERE geracao = ?", Long.class, e.geracao());
        if (n == null || n != rows.getFirst().total()) throw new SnapshotIndisponivel();
        Set<String> esperado = ManifestoKe.verificar(e, rows.getFirst().manifesto(), rows.getFirst().total());
        var identidades = jdbc.query("""
            SELECT caminho, linha_inicio, linha_fim, conteudo_hash
            FROM ke_chunk_v1 WHERE geracao = ?
            """, (rs,i) -> ManifestoKe.entrada(rs.getString("caminho"),rs.getInt("linha_inicio"),
                rs.getInt("linha_fim"),rs.getString("conteudo_hash").stripTrailing()), e.geracao());
        if (identidades.size() != esperado.size() || !Set.copyOf(identidades).equals(esperado))
            throw new SnapshotIndisponivel();
        return esperado;
    }

    List<ResultadoHibrido> buscar(String consulta, EscopoKe escopo, Modo modo, int kRrf, int limite) {
        validarConsulta(consulta, modo, kRrf, limite);
        Objects.requireNonNull(escopo);
        return metricas.medir(modo, Etapa.TOTAL, () -> recuperar(consulta, escopo, modo, kRrf, limite));
    }

    /** Para um plano de várias consultas: o chamador verifica o snapshot antes e depois do plano. */
    List<ResultadoHibrido> buscarVerificado(String consulta, EscopoKe escopo, Modo modo, int kRrf, int limite,
                                            Set<String> entradas) {
        validarConsulta(consulta, modo, kRrf, limite);
        Objects.requireNonNull(escopo);
        return metricas.medir(modo, Etapa.TOTAL, () -> consultar(consulta, escopo, modo, kRrf, limite, entradas));
    }

    private List<ResultadoHibrido> recuperar(String consulta, EscopoKe escopo, Modo modo, int kRrf, int limite) {
        Set<String> entradas = metricas.medir(modo, Etapa.SNAPSHOT, () -> verificarSnapshot(escopo));
        var saida = consultar(consulta, escopo, modo, kRrf, limite, entradas);
        metricas.medir(modo, Etapa.REVALIDACAO, () -> verificarSnapshot(escopo));
        return saida;
    }

    private List<ResultadoHibrido> consultar(String consulta, EscopoKe escopo, Modo modo, int kRrf, int limite,
                                             Set<String> entradas) {
        List<Candidato> lexical = modo == Modo.VETORIAL ? List.of() :
            metricas.medir(modo, Etapa.LEXICAL, () -> buscarLexical(consulta, escopo));
        List<Candidato> vetorial;
        if (modo == Modo.LEXICAL) {
            vetorial = List.of();
        } else {
            var vetor = metricas.medir(modo, Etapa.EMBEDDING,
                () -> ServicoIngestao.formatarVetor(EmbeddingPort.gerarValidado(embedding, consulta)));
            vetorial = metricas.medir(modo, Etapa.VETORIAL, () -> buscarVetorial(vetor, escopo));
        }
        List<ResultadoHibrido> saida;
        if (modo != Modo.HIBRIDA) {
            var ranking = modo == Modo.LEXICAL ? lexical : vetorial;
            saida = ranking.stream().limit(limite).map(Candidato::resultado).toList();
        } else {
            Map<Chave, ResultadoHibrido> resultados = new HashMap<>();
            lexical.forEach(c -> resultados.put(c.id(), c.resultado()));
            vetorial.forEach(c -> resultados.putIfAbsent(c.id(), c.resultado()));
            saida = metricas.medir(modo, Etapa.FUSAO, () -> fusaoRRF(lexical.stream().map(Candidato::id).toList(),
                    vetorial.stream().map(Candidato::id).toList(), kRrf).entrySet().stream()
                .limit(limite).map(s -> comScore(resultados.get(s.getKey()), s.getValue())).toList());
        }
        for (var r : saida) {
            EscopoKe.validarCaminho(r.caminho());
            if (!escopo.geracao().equals(r.geracao()) || !escopo.repositorio().equals(r.repositorio()) ||
                !escopo.commitSha().equals(r.commitSha()) || !DIGEST.equals(r.modeloDigest()) ||
                !TRANSFORMACAO.equals(r.transformacao()) || !Double.isFinite(r.score()) ||
                !HashesKe.sha256(r.conteudo()).equals(r.conteudoHash()) || FiltroSegredos.temSegredo(r.conteudo()) ||
                !entradas.contains(ManifestoKe.entrada(r.caminho(),r.linhaInicio(),r.linhaFim(),r.conteudoHash())))
                throw new SnapshotIndisponivel();
        }
        return saida;
    }

    private static ResultadoHibrido comScore(ResultadoHibrido r, double score) {
        return new ResultadoHibrido(r.repositorio(), r.commitSha(), r.geracao(), r.caminho(),
            r.linhaInicio(), r.linhaFim(), r.conteudo(), r.conteudoHash(), r.modeloDigest(), r.transformacao(), score);
    }

    private static final String COLUNAS = """
        g.repositorio, g.commit_sha, g.geracao, c.caminho, c.linha_inicio,
        c.linha_fim, c.conteudo, c.conteudo_hash, g.modelo_digest, g.transformacao,
        """;
    private static final String FILTRO = """
        FROM ke_chunk_v1 c JOIN ke_snapshot_v1 g ON g.geracao = c.geracao CROSS JOIN q
        WHERE g.geracao = ? AND g.repositorio = ? AND g.commit_sha = ?
          AND g.modelo_digest = ? AND g.transformacao = ?
        """;

    private List<Candidato> buscarLexical(String consulta, EscopoKe e) {
        return jdbc.query("WITH q AS (SELECT plainto_tsquery('portuguese', ?) AS t) SELECT " +
            COLUNAS + " ts_rank_cd(to_tsvector('portuguese', c.conteudo), q.t) AS score " +
            FILTRO + " AND to_tsvector('portuguese', c.conteudo) @@ q.t " +
            "ORDER BY score DESC, c.caminho, c.linha_inicio, c.linha_fim LIMIT ?",
            ServicoRecuperacaoHibrida::mapear, consulta, e.geracao(), e.repositorio(), e.commitSha(),
            DIGEST, TRANSFORMACAO, MAX_CANDIDATOS);
    }

    private List<Candidato> buscarVetorial(String vetor, EscopoKe e) {
        return jdbc.query("WITH q AS (SELECT ?::vector AS v) SELECT " +
            COLUNAS + " 1 - (c.embedding <=> q.v) AS score " + FILTRO +
            " ORDER BY c.embedding <=> q.v, c.caminho, c.linha_inicio, c.linha_fim LIMIT ?",
            ServicoRecuperacaoHibrida::mapear, vetor, e.geracao(), e.repositorio(), e.commitSha(),
            DIGEST, TRANSFORMACAO, MAX_CANDIDATOS);
    }

    private static Candidato mapear(java.sql.ResultSet rs, int i) throws java.sql.SQLException {
        var resultado = new ResultadoHibrido(rs.getString("repositorio"),
            rs.getString("commit_sha").stripTrailing(), rs.getString("geracao").stripTrailing(),
            rs.getString("caminho"), rs.getInt("linha_inicio"), rs.getInt("linha_fim"), rs.getString("conteudo"),
            rs.getString("conteudo_hash").stripTrailing(), rs.getString("modelo_digest").stripTrailing(),
            rs.getString("transformacao"), rs.getDouble("score"));
        return new Candidato(new Chave(resultado.caminho(), resultado.linhaInicio(), resultado.linhaFim()), resultado);
    }

    /** Uma contribuição por identidade/ranking; desempate estável por identidade. */
    static <T extends Comparable<? super T>> LinkedHashMap<T,Double> fusaoRRF(List<T> lexical, List<T> vetorial, int k) {
        if (k < 1 || k > 1000) throw new IllegalArgumentException("k invalido");
        Map<T,Double> scores = new HashMap<>();
        for (List<T> ranking : List.of(lexical, vetorial)) {
            int pos = 0;
            for (T item : new LinkedHashSet<>(ranking)) scores.merge(item, 1.0 / (k + ++pos), Double::sum);
        }
        return scores.entrySet().stream()
            .sorted(Map.Entry.<T,Double>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
            .collect(Collectors.toMap(Map.Entry::getKey,Map.Entry::getValue,(a,b)->a,LinkedHashMap::new));
    }
}
