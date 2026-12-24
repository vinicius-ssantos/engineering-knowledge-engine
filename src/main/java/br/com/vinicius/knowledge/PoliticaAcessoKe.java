package br.com.vinicius.knowledge;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Política de credencial de serviço do piloto, externa ao corpo da requisição.
 * Não substitui OAuth/atestação do Gateway. Sem política válida, não há acesso. */
@Component
@Profile("contexto-api")
class PoliticaAcessoKe {
    private final String arquivo;
    private final Clock clock;
    private static final int MAX_POLICY = 65536;

    record Grant(String tokenSha256, String identity, String repository, String commitSha,
                 String generation, String expiresAt, Boolean revoked) {}
    record Politica(Grant[] grants) {}
    record Identidade(String valor) {}

    @Autowired
    PoliticaAcessoKe(@Value("${ke.v1.grants-file:}") String arquivo) {
        this(arquivo, Clock.systemUTC());
    }

    PoliticaAcessoKe(String arquivo, Clock clock) {
        this.arquivo = arquivo;
        this.clock = clock;
    }

    Optional<Identidade> autorizar(String authorization, EscopoKe escopo) {
        return escopo == null ? Optional.empty() : concessao(authorization)
            .filter(g -> escopo.equals(escopoDe(g).orElse(null)))
            .map(g -> new Identidade(g.identity()));
    }

    /** Escopo fixado na concessão, para consumidores que não escolhem repositório nem revisão. */
    Optional<EscopoKe> escopoDaCredencial(String authorization) {
        return concessao(authorization).flatMap(PoliticaAcessoKe::escopoDe);
    }

    private static Optional<EscopoKe> escopoDe(Grant g) {
        try { return Optional.of(new EscopoKe(g.repository(), g.commitSha(), g.generation())); }
        catch (IllegalArgumentException e) { return Optional.empty(); }
    }

    /** Concessão única, vigente e não revogada da credencial. */
    private Optional<Grant> concessao(String authorization) {
        try {
            if (arquivo == null || arquivo.isBlank() || authorization == null ||
                !authorization.matches("Bearer [A-Za-z0-9._~-]{32,256}")) return Optional.empty();
            String hash = HashesKe.sha256(authorization.substring(7));
            Path p = Path.of(arquivo);
            if (!p.isAbsolute() || !Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)) return Optional.empty();
            byte[] bytes;
            try (var in = Files.newInputStream(p, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
                bytes = in.readNBytes(MAX_POLICY + 1);
            }
            if (bytes.length > MAX_POLICY) return Optional.empty();
            Politica politica = EntradaJsonKe.ler(bytes, Politica.class);
            if (politica == null || politica.grants() == null || politica.grants().length > 256) return Optional.empty();
            Grant match = null;
            for (Grant g : politica.grants()) {
                if (g == null || !EscopoKe.hashValido(g.tokenSha256())) return Optional.empty();
                if (MessageDigest.isEqual(hash.getBytes(StandardCharsets.US_ASCII),
                                          g.tokenSha256().getBytes(StandardCharsets.US_ASCII))) {
                    if (match != null) return Optional.empty();
                    match = g;
                }
            }
            if (match == null || !Boolean.FALSE.equals(match.revoked()) ||
                match.identity() == null || !match.identity().matches("[A-Za-z0-9._@:-]{1,128}") ||
                !clock.instant().isBefore(Instant.parse(match.expiresAt()))) return Optional.empty();
            return Optional.of(match);
        } catch (Exception e) {
            // Não registrar credenciais, arquivo, conteúdo, parâmetros ou exceções.
            return Optional.empty();
        }
    }
}
