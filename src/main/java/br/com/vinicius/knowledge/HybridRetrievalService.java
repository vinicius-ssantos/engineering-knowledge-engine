package br.com.vinicius.knowledge;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Recuperação híbrida RRF (lexical FTS + vetorial pgvector); equivalente a recuperar_m2_hibrida.py + rrf_fusion. */
@Service
@Profile("recuperacao-pgvector")
class HybridRetrievalService {

    static final int K_RRF_DEFAULT = 60;

    private static final Set<String> ALLOWED_FTS_LANGS = Set.of(
        "simple", "portuguese", "english", "spanish", "french", "german", "italian"
    );

    @Value("${ke.modelo-digest:ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d}")
    private String modelDigest;

    @Value("${ke.fts-lang:simple}")
    private String ftsLang;

    @Value("${ke.retrieval.candidate-pool-multiplier:10}")
    private int candidatePoolMultiplier;

    enum Mode { LEXICAL, VECTOR, HYBRID }

    record HybridResult(
        String repository, String commitSha, String path,
        int startLine, int endLine, String content, double score
    ) {}

    private final JdbcTemplate jdbc;
    private final EmbeddingProbe embeddingProbe;
    private final MeterRegistry meterRegistry;

    HybridRetrievalService(JdbcTemplate jdbc, EmbeddingProbe embeddingProbe) {
        this(jdbc, embeddingProbe, null);
    }

    @Autowired
    HybridRetrievalService(JdbcTemplate jdbc, EmbeddingProbe embeddingProbe,
                            @Autowired(required = false) MeterRegistry meterRegistry) {
        this.jdbc = jdbc;
        this.embeddingProbe = embeddingProbe;
        this.meterRegistry = meterRegistry;
    }

    List<HybridResult> search(String query, String repository, Mode mode, int kRrf, int limit) {
        if (limit < 1 || limit > 20) throw new IllegalArgumentException("Limite fora do intervalo [1,20]");
        if (kRrf < 0) throw new IllegalArgumentException("kRrf deve ser não negativo");

        if (meterRegistry != null) {
            return Timer.builder("ke.retrieval.latency")
                .tag("mode", mode.name().toLowerCase())
                .register(meterRegistry)
                .record(() -> doSearch(query, repository, mode, kRrf, limit));
        }
        return doSearch(query, repository, mode, kRrf, limit);
    }

    private List<HybridResult> doSearch(String query, String repository, Mode mode, int kRrf, int limit) {
        List<String> lexical = mode != Mode.VECTOR
            ? searchLexical(query, repository, limit) : List.of();

        List<String> vector;
        if (mode != Mode.LEXICAL) {
            String vec = IngestionService.formatVector(embeddingProbe.generate(query));
            vector = searchVector(vec, repository, limit);
        } else {
            vector = List.of();
        }

        List<String> paths = switch (mode) {
            case LEXICAL -> lexical.subList(0, Math.min(limit, lexical.size()));
            case VECTOR  -> vector.subList(0, Math.min(limit, vector.size()));
            case HYBRID  -> {
                var rrf = rrfFusion(lexical, vector, kRrf);
                yield rrf.keySet().stream().limit(limit).toList();
            }
        };

        var results = fetchChunks(paths, repository);
        if (meterRegistry != null) {
            Counter.builder("ke.retrieval.chunks_returned")
                .tag("mode", mode.name().toLowerCase())
                .register(meterRegistry)
                .increment(results.size());
        }
        return results;
    }

    private List<String> searchLexical(String query, String repository, int limit) {
        String lang = ALLOWED_FTS_LANGS.contains(ftsLang) ? ftsLang : "simple";
        return jdbc.queryForList(
            "SELECT caminho FROM fonte_chunk " +
            "WHERE repositorio = ? AND modelo_digest = ? " +
            "AND to_tsvector(?::regconfig, conteudo) @@ plainto_tsquery(?::regconfig, ?) " +
            "GROUP BY caminho ORDER BY MAX(ts_rank(to_tsvector(?::regconfig, conteudo), " +
            "plainto_tsquery(?::regconfig, ?))) DESC, caminho LIMIT ?",
            String.class, repository, modelDigest, lang, lang, query, lang, lang, query, limit * candidatePoolMultiplier
        );
    }

    private List<String> searchVector(String vector, String repository, int limit) {
        return jdbc.queryForList(
            "SELECT caminho FROM fonte_chunk " +
            "WHERE repositorio = ? AND modelo_digest = ? " +
            "GROUP BY caminho ORDER BY MIN(embedding <=> ?::vector), caminho LIMIT ?",
            String.class, repository, modelDigest, vector, limit * candidatePoolMultiplier
        );
    }

    /** RRF(d) = Σ 1/(k + rank(d)) para cada ranking que contém d, equivalente a rrf_fusion() em Python. */
    static LinkedHashMap<String, Double> rrfFusion(List<String> lexical, List<String> vector, int k) {
        if (k < 0) throw new IllegalArgumentException("kRrf deve ser não negativo");
        Map<String, Double> scores = new HashMap<>();
        for (int i = 0; i < lexical.size(); i++) {
            scores.merge(lexical.get(i), 1.0 / ((double) k + i + 1), Double::sum);
        }
        for (int i = 0; i < vector.size(); i++) {
            scores.merge(vector.get(i), 1.0 / ((double) k + i + 1), Double::sum);
        }
        return scores.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue,
                (a, b) -> a, LinkedHashMap::new
            ));
    }

    private List<HybridResult> fetchChunks(List<String> paths, String repository) {
        if (paths.isEmpty()) return List.of();
        var rows = jdbc.query(con -> {
            var ps = con.prepareStatement(
                "SELECT DISTINCT ON (caminho) repositorio, commit_sha, caminho, " +
                "linha_inicio, linha_fim, conteudo " +
                "FROM fonte_chunk " +
                "WHERE repositorio = ? AND modelo_digest = ? AND caminho = ANY(?) " +
                "ORDER BY caminho, linha_inicio"
            );
            ps.setString(1, repository);
            ps.setString(2, modelDigest);
            ps.setArray(3, con.createArrayOf("text", paths.toArray(new String[0])));
            return ps;
        }, (rs, i) -> new HybridResult(
            rs.getString("repositorio"), rs.getString("commit_sha"),
            rs.getString("caminho"), rs.getInt("linha_inicio"),
            rs.getInt("linha_fim"), rs.getString("conteudo"), 0.0
        ));
        // Preserve RRF ranking order from input paths
        Map<String, HybridResult> byPath = rows.stream()
            .collect(Collectors.toMap(HybridResult::path, r -> r));
        return paths.stream().map(byPath::get).filter(Objects::nonNull).toList();
    }
}
