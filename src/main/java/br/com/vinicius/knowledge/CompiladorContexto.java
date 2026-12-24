package br.com.vinicius.knowledge;

import java.util.*;
import java.util.regex.Pattern;

/** Plano e classificação determinísticos de contexto por tarefa. Não consulta modelo gerador nem executa a tarefa. */
final class CompiladorContexto {
    private CompiladorContexto() {}

    static final int MAX_CONSULTAS = 8;

    enum Categoria { REQUISITO, DECISAO, CONTRATO, CODIGO, TESTE, RESTRICAO, DOCUMENTACAO }

    enum Tipo {
        BUG(Categoria.CODIGO, Categoria.TESTE), FEATURE(Categoria.REQUISITO, Categoria.CODIGO),
        REVIEW(Categoria.CODIGO, Categoria.DECISAO), IMPACTO(Categoria.CONTRATO, Categoria.CODIGO),
        TESTE(Categoria.CODIGO, Categoria.TESTE);

        final List<Categoria> obrigatorias;
        Tipo(Categoria... c) { obrigatorias = List.of(c); }
    }

    record Consulta(String texto, String motivo) {}

    // camelCase, PascalCase composto, snake_case ou nomes com ponto.
    private static final Pattern IDENTIFICADOR = Pattern.compile(
        "[A-Za-z][a-z0-9]+(?:[A-Z][A-Za-z0-9]*)+|[A-Za-z][A-Za-z0-9]*(?:[_.][A-Za-z0-9]+)+");
    private static final Pattern PALAVRA = Pattern.compile("\\p{L}{6,}");

    static List<Consulta> planejar(String objetivo) {
        Map<String,String> consultas = new LinkedHashMap<>();
        consultas.put(objetivo, "objetivo completo");
        var id = IDENTIFICADOR.matcher(objetivo);
        for (int n = 0; n < 4 && id.find(); )
            if (consultas.putIfAbsent(id.group(), "identificador citado no objetivo") == null) n++;
        var palavra = PALAVRA.matcher(objetivo);
        for (int n = 0; n < 3 && consultas.size() < MAX_CONSULTAS && palavra.find(); )
            if (consultas.putIfAbsent(palavra.group(), "termo do objetivo") == null) n++;
        return consultas.entrySet().stream().limit(MAX_CONSULTAS)
            .map(e -> new Consulta(e.getKey(), e.getValue())).toList();
    }

    static Categoria classificar(String caminho) {
        String c = caminho.toLowerCase(Locale.ROOT);
        String nome = c.substring(c.lastIndexOf('/') + 1);
        if (c.startsWith("src/test/") || c.contains("/src/test/") || nome.endsWith("test.java")) return Categoria.TESTE;
        if (nome.equals("agents.md") || nome.equals("security.md") || nome.startsWith("threat-model")) return Categoria.RESTRICAO;
        if (c.startsWith("adr/") || c.contains("/adr/")) return Categoria.DECISAO;
        if (c.contains("contrato") || c.contains("contract") || c.contains("openapi") || c.contains("schema"))
            return Categoria.CONTRATO;
        if (c.startsWith("openspec/") || c.contains("/specs/")) return Categoria.REQUISITO;
        if (nome.endsWith(".java")) return Categoria.CODIGO;
        return Categoria.DOCUMENTACAO;
    }

    /** Alterna categorias, obrigatórias primeiro, preservando a ordem de recuperação em cada uma. */
    static <T> List<T> intercalar(Map<Categoria,List<T>> porCategoria, Collection<Categoria> obrigatorias) {
        var ordem = new LinkedHashSet<Categoria>(obrigatorias);
        ordem.addAll(Arrays.asList(Categoria.values()));
        List<T> saida = new ArrayList<>();
        boolean restam = true;
        for (int i = 0; restam; i++) {
            restam = false;
            for (var c : ordem) {
                var lista = porCategoria.getOrDefault(c, List.of());
                if (i < lista.size()) { saida.add(lista.get(i)); restam = true; }
            }
        }
        return saida;
    }
}
