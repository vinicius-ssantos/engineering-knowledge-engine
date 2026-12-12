package br.com.vinicius.knowledge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class BenchmarkRankingTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test void confereCoberturaEscoposEMetricasDoRelatorio() throws IOException {
        var pasta = Path.of("benchmark");
        var relatorio = mapper.readTree(Files.readAllBytes(pasta.resolve("ranking-ke-m11.json")));
        var manifesto = mapper.readTree(Files.readAllBytes(pasta.resolve("manifesto-ranking-ke-m11.json")));
        assertEquals(manifesto.required("revisionSha"), relatorio.required("testedRevision"));
        var arquivos = manifesto.required("references");
        for (String nome : List.of("politica-ke-m11", "manifesto-holdout", "inventario-corpus", "ranking-ke-m11")) {
            assertEquals(HashesKe.sha256(Files.readAllBytes(pasta.resolve(nome + ".json"))),
                arquivos.required(nome).asText());
        }
        assertEquals(arquivos.required("politica-ke-m11"), manifesto.required("policySha256"));
        assertEquals(arquivos.required("manifesto-holdout"), manifesto.required("sourceManifestSha256"));
        assertEquals(arquivos.required("inventario-corpus"), manifesto.required("corpusSha256"));
        assertEquals(relatorio.required("query_sha256"), manifesto.required("querySetSha256"));
        assertEquals(relatorio.required("model_digest"), manifesto.required("modeloDigest"));
        assertEquals(ServicoRecuperacaoHibrida.TRANSFORMACAO, manifesto.required("transformVersion").asText());
        var perguntas = Files.readAllBytes(pasta.resolve("consultas-holdout.json"));
        var snapshots = mapper.readTree(Files.readAllBytes(pasta.resolve("snapshots.json")));
        var linhas = relatorio.required("queries");
        assertEquals("EXECUTED", relatorio.required("status").asText());
        assertEquals(HashesKe.sha256(perguntas), relatorio.required("query_sha256").asText());
        assertEquals(EmbeddingKeV1.DIGEST, relatorio.required("model_digest").asText());
        assertEquals(50, linhas.size());
        var escopos = relatorio.required("scopes");
        assertEquals(4, escopos.size());
        int total = 0;
        for (var repo : snapshots.propertyNames()) {
            var escopo = escopos.required(repo);
            assertEquals("vinicius-ssantos/" + repo, escopo.required("repository").asText());
            assertEquals(snapshots.get(repo), escopo.required("commitSha"));
            assertTrue(EscopoKe.hashValido(escopo.required("generation").asText()));
            int documentos = escopo.required("documents").asInt();
            assertTrue(documentos > 0 && escopo.required("chunks").asInt() >= documentos);
            total += documentos;
        }
        assertEquals(71, total);
        int index = 0;
        for (var pergunta : mapper.readTree(perguntas)) {
            var linha = linhas.required(index++);
            String id = pergunta.required("id").asText();
            assertEquals(id, linha.required("id").asText());
            assertEquals(pergunta.get("language"), linha.required("language"));
            boolean elegivel = !Set.of("H05", "H06").contains(id);
            assertEquals(elegivel, linha.required("reference_eligible").asBoolean());
            String classe = java.util.regex.Pattern.compile("\\b[A-Z]{2,}\\b|[_/]|[a-z][A-Z]")
                .matcher(pergunta.required("query").asText()).find() ? "technical" : "natural";
            assertEquals(classe, linha.required("class").asText());
        }
        assertEquals(50, index);
        for (String modo : List.of("lexical", "vetorial", "hibrida")) {
            var resumo = relatorio.required("summary").required(modo);
            for (String grupo : List.of("all", "technical", "natural", "pt-BR", "en")) {
                conferir(linhas, modo, grupo, resumo.required(grupo));
            }
        }
    }

    private static void conferir(JsonNode linhas, String modo, String grupo, JsonNode resumo) {
        int arquivo = 0, trecho = 0;
        double rr = 0;
        List<Double> tempos = new ArrayList<>();
        for (var linha : linhas) {
            if (!grupo.equals("all") && !grupo.equals(linha.get("class").asText())
                    && !grupo.equals(linha.get("language").asText())) continue;
            var resultado = linha.required(modo);
            int n = resultado.required("returned").asInt();
            int doc = resultado.required("file").asInt();
            int faixa = resultado.required("overlap").asInt();
            assertTrue(n >= 0 && n <= 10 && doc >= 0 && doc <= n && faixa >= 0 && faixa <= n);
            if (!linha.get("reference_eligible").asBoolean()) assertEquals(0, doc);
            if (doc > 0) arquivo++;
            if (faixa > 0) {
                assertTrue(doc > 0 && doc <= faixa);
                trecho++;
                rr += 1.0 / faixa;
            }
            double ms = resultado.required("ms").asDouble();
            assertTrue(ms > 0 && Double.isFinite(ms));
            tempos.add(ms);
        }
        Collections.sort(tempos);
        assertFalse(tempos.isEmpty());
        assertEquals(tempos.size(), resumo.required("n").asInt());
        assertEquals(arquivo, resumo.required("file_hits").asInt());
        assertEquals(trecho, resumo.required("overlap_hits").asInt());
        assertEquals(rr / tempos.size(), resumo.required("mrr_overlap").asDouble(), 0.0000051);
        assertEquals(tempos.get((int)Math.ceil(0.50 * tempos.size()) - 1), resumo.required("p50_ms").asDouble());
        assertEquals(tempos.get((int)Math.ceil(0.95 * tempos.size()) - 1), resumo.required("p95_ms").asDouble());
    }
}
