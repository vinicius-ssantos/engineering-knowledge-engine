package br.com.vinicius.knowledge;

import java.util.List;
import java.util.regex.Pattern;

/** Remove padrões de segredo de texto retornado pela recuperação; equivalente a PADROES_SEGREDO em recuperar_m3_api.py. */
class FiltroSegredos {

    static final String PLACEHOLDER = "[SEGREDO_REMOVIDO]";

    private static final List<Pattern> PADROES = List.of(
        // PKCS#8 (simples ou cifrado), formatos por algoritmo e bloco PGP.
        Pattern.compile("-----BEGIN (?:[A-Z0-9]+ )*PRIVATE KEY(?: BLOCK)?-----"),
        Pattern.compile("\\bgh[ou]_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bgithub_pat_[A-Za-z0-9_]{22,}"),
        Pattern.compile("\\b(?:AKIA|ASIA)[0-9A-Z]{16}\\b"),
        Pattern.compile("\\bsk-(?:proj|ant)-[A-Za-z0-9_-]{20,}"),
        Pattern.compile("\\bghp_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bghs_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bghr_[A-Za-z0-9]{36}\\b"),
        Pattern.compile("\\bsk-[A-Za-z0-9]{48}\\b"),
        Pattern.compile("(?i)\\bapi[_-]?key\\s*[:=]\\s*['\"]?([A-Za-z0-9/+_\\-]{20,})['\"]?"),
        Pattern.compile("(?i)\\b(?:password|passwd)\\s*[:=]\\s*['\"]?([A-Za-z0-9/+_\\-!@#$%^&*]{8,})['\"]?"),
        Pattern.compile("(?i)Authorization:\\s*Bearer\\s+([A-Za-z0-9._\\-]{20,})")
    );

    record Resultado(String texto, int substituicoes) {}

    static Resultado aplicar(String texto) {
        int total = 0;
        for (Pattern p : PADROES) {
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
        return new Resultado(texto, total);
    }

    static boolean temSegredo(String texto) {
        for (Pattern p : PADROES) {
            if (p.matcher(texto).find()) return true;
        }
        return false;
    }
}
