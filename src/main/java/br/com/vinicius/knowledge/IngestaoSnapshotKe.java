package br.com.vinicius.knowledge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** Publicação atômica de geração imutável; nenhuma inferência ocorre dentro da transação. */
@Service
@Profile("recuperacao-pgvector & ingestao-corpus")
class IngestaoSnapshotKe {
    record Entrada(String repository, String commitSha, List<String> paths) {}
    record Publicacao(EscopoKe escopo, int chunks, boolean nova) {}
    private final JdbcTemplate jdbc;
    private final EmbeddingKeV1 embedding;

    IngestaoSnapshotKe(JdbcTemplate jdbc, EmbeddingKeV1 embedding) {
        this.jdbc=jdbc;
        this.embedding=embedding;
    }

    Publicacao publicar(Path raiz, String repoPermitido, String commitPermitido, Entrada entrada) throws IOException {
        if (entrada == null || !Objects.equals(repoPermitido,entrada.repository()) ||
            !Objects.equals(commitPermitido,entrada.commitSha()) || entrada.paths()==null ||
            entrada.paths().isEmpty() || entrada.paths().size()>100)
            throw new IllegalArgumentException("manifesto nao autorizado");
        var leitor = new LeitorGitKe(raiz,repoPermitido,commitPermitido);
        var caminhos = new TreeSet<>(entrada.paths());
        if (caminhos.size()!=entrada.paths().size()) throw new IllegalArgumentException("caminho duplicado");
        List<ManifestoKe.Trecho> trechos = new ArrayList<>();
        long totalBytes=0;
        for (String path : caminhos) {
            String s=leitor.ler(commitPermitido,path);
            totalBytes+=s.getBytes(StandardCharsets.UTF_8).length;
            if (totalBytes>524288) throw new IllegalArgumentException("corpus excede limite");
            trechos.addAll(LeitorGitKe.dividir(path,s));
            if (trechos.size()>512) throw new IllegalArgumentException("chunks excedem limite");
        }
        String manifesto=ManifestoKe.gerar(repoPermitido,commitPermitido,trechos);
        EscopoKe escopo=new EscopoKe(repoPermitido,commitPermitido,HashesKe.sha256(manifesto));
        Integer existente=jdbc.queryForObject("SELECT count(*) FROM ke_snapshot_v1 WHERE geracao=?",Integer.class,escopo.geracao());
        if (existente!=null && existente>0) {
            // Reutilização só após confirmar metadados e todos os hashes/identidades no banco.
            verificarExistente(escopo,manifesto,trechos);
            return new Publicacao(escopo,trechos.size(),false);
        }
        List<String> vetores=new ArrayList<>();
        for (var t:trechos) {
            float[] vetor=embedding.gerar(t.conteudo());
            EmbeddingKeV1.validar(vetor);
            vetores.add(ServicoIngestao.formatarVetor(vetor));
        }
        var tx=new TransactionTemplate(new DataSourceTransactionManager(Objects.requireNonNull(jdbc.getDataSource())));
        Boolean nova=tx.execute(status -> {
            int inserted=jdbc.update("""
                INSERT INTO ke_snapshot_v1 (geracao,repositorio,commit_sha,modelo_digest,transformacao,manifesto,total_chunks)
                VALUES (?,?,?,?,?,?,?) ON CONFLICT (geracao) DO NOTHING
                """,escopo.geracao(),escopo.repositorio(),escopo.commitSha(),EmbeddingKeV1.DIGEST,
                ServicoRecuperacaoHibrida.TRANSFORMACAO,manifesto,trechos.size());
            if(inserted==0) { verificarExistente(escopo,manifesto,trechos); return false; }
            for(int i=0;i<trechos.size();i++){
                var t=trechos.get(i);
                jdbc.update("""
                    INSERT INTO ke_chunk_v1(geracao,caminho,linha_inicio,linha_fim,conteudo,conteudo_hash,embedding)
                    VALUES (?,?,?,?,?,?,?::vector)
                    """,escopo.geracao(),t.caminho(),t.inicio(),t.fim(),t.conteudo(),t.hash(),vetores.get(i));
            }
            verificarExistente(escopo,manifesto,trechos);
            return true;
        });
        return new Publicacao(escopo,trechos.size(),Boolean.TRUE.equals(nova));
    }

    private void verificarExistente(EscopoKe e,String manifesto,List<ManifestoKe.Trecho> trechos) {
        Integer n=jdbc.queryForObject("""
            SELECT count(*) FROM ke_snapshot_v1 WHERE geracao=? AND repositorio=? AND commit_sha=?
            AND modelo_digest=? AND transformacao=? AND manifesto=? AND total_chunks=?
            """,Integer.class,e.geracao(),e.repositorio(),e.commitSha(),EmbeddingKeV1.DIGEST,
            ServicoRecuperacaoHibrida.TRANSFORMACAO,manifesto,trechos.size());
        if(n==null || n!=1) throw new IllegalStateException("geracao divergente");
        var encontrados=jdbc.query("""
            SELECT caminho,linha_inicio,linha_fim,conteudo,conteudo_hash FROM ke_chunk_v1 WHERE geracao=?
            """,(rs,i)->{
                String hash=rs.getString("conteudo_hash").stripTrailing();
                if(!HashesKe.sha256(rs.getString("conteudo")).equals(hash)) throw new IllegalStateException("hash divergente");
                return ManifestoKe.entrada(rs.getString("caminho"),rs.getInt("linha_inicio"),rs.getInt("linha_fim"),hash);
            },e.geracao());
        if(encontrados.size()!=trechos.size() || !Set.copyOf(encontrados).equals(
            ManifestoKe.verificar(e,manifesto,trechos.size()))) throw new IllegalStateException("geracao incompleta");
    }
}
