package br.com.vinicius.knowledge;

import java.nio.file.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Ingestão v1 opt-in de manifesto e raiz Git explicitamente autorizados. */
@Component
@Profile("recuperacao-pgvector & ingestao-corpus")
class IngestaoCorpusRunner implements CommandLineRunner {
    private static final Logger log=LoggerFactory.getLogger(IngestaoCorpusRunner.class);
    private final IngestaoSnapshotKe ingestao;
    private final ObjectMapper mapper;

    @Value("${ke.v1.repo-root:}") private String raiz;
    @Value("${ke.v1.manifest-file:}") private String manifesto;
    @Value("${ke.v1.allowed-repository:}") private String repo;
    @Value("${ke.v1.allowed-commit:}") private String commit;
    private final Environment environment;

    IngestaoCorpusRunner(IngestaoSnapshotKe ingestao,ObjectMapper mapper,Environment environment) {
        this.ingestao=ingestao;
        this.mapper=mapper;
        this.environment=environment;
    }

    @Override public void run(String... args) throws Exception {
        if (environment.acceptsProfiles(Profiles.of("contexto-api")))
            throw new IllegalStateException("perfis leitor e escritor devem ser separados");
        if (raiz.isBlank() || manifesto.isBlank() || repo.isBlank() || commit.isBlank())
            throw new IllegalArgumentException("configuracao explicita obrigatoria");
        Path file=Path.of(manifesto);
        if(!file.isAbsolute() || !Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))
            throw new IllegalArgumentException("manifesto invalido");
        byte[] bytes;
        try(var in=Files.newInputStream(file,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
            bytes=in.readNBytes(65537);
        }
        if(bytes.length>65536) throw new IllegalArgumentException("manifesto excede limite");
        var entrada=mapper.readValue(bytes,IngestaoSnapshotKe.Entrada.class);
        var p=ingestao.publicar(Path.of(raiz),repo,commit,entrada);
        log.info("ke_v1_publicacao geracao={} chunks={} nova={}",p.escopo().geracao(),p.chunks(),p.nova());
    }
}
