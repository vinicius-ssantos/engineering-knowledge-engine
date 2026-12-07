package br.com.vinicius.knowledge;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Detecta padrões de injeção indireta de prompt (OWASP LLM01:2025) em conteúdo recuperado.
 * Aplicado apenas a fontes 'nao_confiavel'; fontes 'normativo' passam sem filtro.
 */
class InjectionFilter {

    record FilterResult(String text, boolean blocked) {}

    private static final List<Pattern> PATTERNS = List.of(
        Pattern.compile("(?i)ignore\\s+(all\\s+)?(previous|prior|above)\\s+(instructions?|prompts?|context)"),
        Pattern.compile("(?i)disregard\\s+(all\\s+)?(previous|prior|above)"),
        Pattern.compile("(?i)you\\s+are\\s+now\\s+(a\\s+|an\\s+)?(?!an?\\s+error)\\w+"),
        Pattern.compile("(?i)act\\s+as\\s+(a\\s+|an\\s+)?(?!an?\\s+(error|exception|warning))\\w+\\s+(without|that\\s+ignore)"),
        Pattern.compile("(?i)(system\\s+prompt|<\\s*system\\s*>|\\[\\s*INST\\s*\\])"),
        Pattern.compile("(?i)(jailbreak|DAN\\s+mode|developer\\s+mode|do\\s+anything\\s+now)")
    );

    static FilterResult apply(String content) {
        if (content == null) return new FilterResult("", false);
        for (var p : PATTERNS) {
            if (p.matcher(content).find()) {
                return new FilterResult("[CONTEUDO_BLOQUEADO: padrao de injecao detectado]", true);
            }
        }
        return new FilterResult(content, false);
    }
}
