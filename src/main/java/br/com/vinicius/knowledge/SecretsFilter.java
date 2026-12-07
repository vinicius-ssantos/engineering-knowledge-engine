package br.com.vinicius.knowledge;

import java.util.List;
import java.util.regex.Pattern;

/** Remove padrões de segredo de texto retornado pela recuperação; equivalente a PADROES_SEGREDO em recuperar_m3_api.py. */
class SecretsFilter {

    static final String PLACEHOLDER = "[SEGREDO_REMOVIDO]";

    private static final List<Pattern> PATTERNS = List.of(
        Pattern.compile("-----BEGIN (?:RSA|EC|DSA|OPENSSH|PGP) PRIVATE KEY-----"),
        Pattern.compile("\\bghp_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bghs_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bghr_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bsk-[A-Za-z0-9]{48}\\b"),
        Pattern.compile("(?i)\\bapi[_-]?key\\s*[:=]\\s*['\"]?([A-Za-z0-9/+_\\-]{20,})['\"]?"),
        Pattern.compile("(?i)\\b(?:password|passwd)\\s*[:=]\\s*['\"]?([A-Za-z0-9/+_\\-!@#$%^&*]{8,})['\"]?"),
        Pattern.compile("(?i)Authorization:\\s*Bearer\\s+([A-Za-z0-9._\\-]{20,})")
    );

    record FilterResult(String text, int substitutions) {}

    static FilterResult apply(String texto) {
        int total = 0;
        for (Pattern p : PATTERNS) {
            var m = p.matcher(texto);
            int count = 0;
            var sb = new StringBuffer();
            while (m.find()) {
                count++;
                m.appendReplacement(sb, PLACEHOLDER);
            }
            m.appendTail(sb);
            total += count;
            texto = sb.toString();
        }
        return new FilterResult(texto, total);
    }

    static boolean hasSecret(String texto) {
        for (Pattern p : PATTERNS) {
            if (p.matcher(texto).find()) return true;
        }
        return false;
    }
}
