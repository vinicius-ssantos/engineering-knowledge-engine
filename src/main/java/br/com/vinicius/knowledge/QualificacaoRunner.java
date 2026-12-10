package br.com.vinicius.knowledge;

import tools.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Gate M11: evidência histórica nunca autoriza a API v1. */
@Component
@Profile("qualificacao")
class QualificacaoRunner implements CommandLineRunner {
    private final ObjectMapper mapper;

    QualificacaoRunner(ObjectMapper mapper) { this.mapper = mapper; }

    @Override
    public void run(String... args) throws Exception {
        var resultado = verificar(detectarRaiz());
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(resultado));
        if (Arrays.asList(args).contains("--require-go") && !"GO".equals(resultado.get("decisao"))) {
            System.exit(2);
        }
    }

    Map<String, Object> verificar(Path root) {
        var checks = new LinkedHashMap<String, String>();
        var bloqueadores = new ArrayList<String>();
        // Os resultados M5/M6 permanecem no Git para comparação, jamais como aprovação M11.
        checks.put("historico_m5_m6", "HISTORICAL_ONLY");
        try {
            var p = mapper.readTree(root.resolve("benchmark/politica-ke-m11.json").toFile());
            boolean valida = p.path("schemaVersion").asInt(-1) == 1
                && "KE-M11-v1".equals(p.path("policyId").asText())
                && p.path("recall_at_10_min").isNumber()
                && p.path("recall_at_10_min").asDouble() == 0.85
                && p.path("p95_quente_ms_max").isNumber()
                && p.path("p95_quente_ms_max").asDouble() == 500.0
                && EmbeddingKeV1.DIGEST.equals(p.path("modelo_digest").asText());
            checks.put("politica_m11", valida ? "PASS" : "FAIL");
            if (!valida) bloqueadores.add("politica M11 invalida");
        } catch (Exception e) {
            checks.put("politica_m11", "FAIL");
            bloqueadores.add("politica M11 ausente ou invalida");
        }
        // A promoção é deliberadamente desabilitada enquanto o protocolo #96 não
        // produzir evidências reproduzidas e um verificador de proveniência independente.
        // Um JSON arbitrário contendo GO ou PASS não é uma autorização.
        checks.put("baseline_java_holdout", "NOT_TESTED");
        checks.put("consumidor_real", "NOT_TESTED");
        checks.put("verificador_evidencia_m11", "NOT_TESTED");
        bloqueadores.add("baseline Java holdout e consumidor real ainda nao qualificados");
        bloqueadores.add("verificador de evidencias M11 pendente (#96)");
        return Map.of("decisao", "NO_GO", "bloqueadores", bloqueadores,
            "checks", checks, "root", root.toString());
    }

    static Path detectarRaiz() {
        Path inicial = Path.of("").toAbsolutePath();
        Path cur = inicial;
        while (cur != null && !Files.exists(cur.resolve("benchmark/politica-ke-m11.json"))) cur = cur.getParent();
        return cur == null ? inicial : cur;
    }
}
