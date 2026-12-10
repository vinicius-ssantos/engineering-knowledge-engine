package br.com.vinicius.knowledge;

import java.util.regex.Pattern;

/** Identidade de revisão e geração do contrato KE v1; nunca representa autorização por si só. */
record EscopoKe(String repositorio, String commitSha, String geracao) {
    private static final Pattern REPO = Pattern.compile("[a-z0-9][a-z0-9._-]{0,99}/[a-z0-9][a-z0-9._-]{0,99}");
    private static final Pattern SHA = Pattern.compile("[0-9a-f]{40}");
    private static final Pattern HASH = Pattern.compile("[0-9a-f]{64}");

    EscopoKe {
        validarRepo(repositorio);
        validarSha(commitSha);
        if (geracao == null || !HASH.matcher(geracao).matches()) throw new IllegalArgumentException("geracao invalida");
    }

    static void validarRepo(String repo) {
        if (repo == null || !REPO.matcher(repo).matches() || repo.contains(".."))
            throw new IllegalArgumentException("repositorio invalido");
    }

    static void validarSha(String sha) {
        if (sha == null || !SHA.matcher(sha).matches()) throw new IllegalArgumentException("revisao invalida");
    }

    static boolean hashValido(String hash) {
        return hash != null && HASH.matcher(hash).matches();
    }

    static void validarCaminho(String path) {
        if (path == null || path.isBlank() || path.length() > 512 || path.contains("\\")
                || path.contains(":") || path.startsWith("/") || path.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("caminho invalido");
        for (String parte : path.split("/", -1))
            if (parte.isBlank() || parte.equals(".") || parte.equals("..") || parte.equalsIgnoreCase(".git"))
                throw new IllegalArgumentException("caminho invalido");
    }
}
