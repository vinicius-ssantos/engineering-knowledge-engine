package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Política local de um principal; valores são definidos exclusivamente no servidor. */
@Component
@Profile("contexto-api")
class ContextAuthorization {
    private final String token;
    private final String identity;
    private final Set<String> repositories;
    private final Set<String> normativeRepositories;

    ContextAuthorization(@Value("${ke.auth.token:}") String token,
                         @Value("${ke.auth.identity:}") String identity,
                         @Value("${ke.auth.repositories:}") String repositories,
                         @Value("${ke.auth.normative-repositories:}") String normativeRepositories) {
        this.token = token;
        this.identity = identity;
        this.repositories = parse(repositories);
        this.normativeRepositories = parse(normativeRepositories);
    }

    boolean allows(String suppliedToken, String repository) {
        return token != null && !token.isBlank() && identity != null && !identity.isBlank()
            && suppliedToken != null && MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), suppliedToken.getBytes(StandardCharsets.UTF_8))
            && repository != null && repositories.contains(repository);
    }

    String identity() { return identity; }
    Set<String> repositories() { return repositories; }
    boolean isNormative(String repository) { return normativeRepositories.contains(repository); }

    private static Set<String> parse(String value) {
        if (value == null) return Set.of();
        return Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableSet());
    }
}
