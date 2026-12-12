package br.com.vinicius.knowledge;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@EnabledIfEnvironmentVariable(named="KE_V1_TEST_DSN",matches=".+")
class RecuperacaoConfiavelPgVectorTest {
    static final String SCHEMA="ke_fixture_"+UUID.randomUUID().toString().replace("-","");
    static final String SHA1="a".repeat(40),SHA2="b".repeat(40);
    static JdbcTemplate admin,jdbc;
    EmbeddingKeV1 embedding;
    ServicoRecuperacaoHibrida service;

    @BeforeAll static void iniciar() throws Exception {
        String dsn=System.getenv("KE_V1_TEST_DSN");
        // Nunca executar em banco compartilhado; somente DB de fixture explicitamente nomeado.
        if(!dsn.matches("jdbc:postgresql://127\\.0\\.0\\.1:[0-9]+/ke_m11_fixture")) throw new IllegalArgumentException("DSN de fixture obrigatorio");
        String usuario=Objects.requireNonNull(System.getenv("KE_V1_TEST_USER"));
        String senha=Objects.requireNonNull(System.getenv("KE_V1_TEST_PASSWORD"));
        admin=new JdbcTemplate(new DriverManagerDataSource(dsn,usuario,senha));
        admin.execute("CREATE EXTENSION IF NOT EXISTS vector");
        admin.execute("CREATE SCHEMA "+SCHEMA);
        jdbc=new JdbcTemplate(new DriverManagerDataSource(dsn+"?currentSchema="+SCHEMA+",public",usuario,senha));
        String sql;
        try(var in=RecuperacaoConfiavelPgVectorTest.class.getResourceAsStream("/db/schema-v1.sql")){
            sql=new String(Objects.requireNonNull(in).readAllBytes(),StandardCharsets.UTF_8);
        }
        jdbc.execute(sql);
    }
    @AfterAll static void limpar(){ if(admin!=null)admin.execute("DROP SCHEMA IF EXISTS "+SCHEMA+" CASCADE"); }
    @BeforeEach void preparar(){
        embedding=mock(EmbeddingKeV1.class);
        service=new ServicoRecuperacaoHibrida(jdbc,embedding);
        jdbc.execute("DELETE FROM ke_chunk_v1");
        jdbc.execute("DELETE FROM ke_snapshot_v1");
    }
    static float[] vetor(int pos){float[] v=new float[1024];v[pos]=1;return v;}
    EscopoKe inserir(String repo,String sha,List<ManifestoKe.Trecho> t,int... pos){
        String m=ManifestoKe.gerar(repo,sha,t);
        var e=new EscopoKe(repo,sha,HashesKe.sha256(m));
        jdbc.update("INSERT INTO ke_snapshot_v1(geracao,repositorio,commit_sha,modelo_digest,transformacao,manifesto,total_chunks) VALUES (?,?,?,?,?,?,?)",
            e.geracao(),repo,sha,EmbeddingKeV1.DIGEST,ServicoRecuperacaoHibrida.TRANSFORMACAO,m,t.size());
        for(int i=0;i<t.size();i++){
            var c=t.get(i);
            jdbc.update("INSERT INTO ke_chunk_v1(geracao,caminho,linha_inicio,linha_fim,conteudo,conteudo_hash,embedding) VALUES (?,?,?,?,?,?,?::vector)",
                e.geracao(),c.caminho(),c.inicio(),c.fim(),c.conteudo(),c.hash(),ServicoIngestao.formatarVetor(vetor(pos[i])));
        }
        return e;
    }
    EscopoKe fixture(){
        var e=inserir("owner/repo",SHA1,List.of(
            new ManifestoKe.Trecho("a.md",1,1,"introducao"),
            new ManifestoKe.Trecho("a.md",15,16,"configuracao kafka autorizada"),
            new ManifestoKe.Trecho("b.md",1,1,"outro trecho")),1,0,2);
        inserir("owner/repo",SHA2,List.of(new ManifestoKe.Trecho("a.md",1,1,"configuracao kafka nova revisao")),0);
        inserir("other/repo",SHA1,List.of(new ManifestoKe.Trecho("a.md",1,1,"configuracao kafka outro repo")),0);
        return e;
    }
    @Test void tresEstrategiasSelecionamChunkExatoSemMisturarRevisao(){
        var e=fixture();
        var lexical=service.buscar("kafka",e,ServicoRecuperacaoHibrida.Modo.LEXICAL,60,5);
        assertEquals(1,lexical.size()); assertEquals(15,lexical.getFirst().linhaInicio()); assertTrue(lexical.getFirst().score()>0);
        verifyNoInteractions(embedding);
        when(embedding.gerar("kafka")).thenReturn(vetor(0));
        for(var modo:List.of(ServicoRecuperacaoHibrida.Modo.VETORIAL,ServicoRecuperacaoHibrida.Modo.HIBRIDA)){
            var r=service.buscar("kafka",e,modo,60,3);
            assertEquals(15,r.getFirst().linhaInicio()); assertTrue(r.getFirst().score()>0);
            assertTrue(r.stream().allMatch(x->x.commitSha().equals(SHA1)&&x.repositorio().equals("owner/repo")&&x.geracao().equals(e.geracao())));
            assertEquals(r,service.buscar("kafka",e,modo,60,3));
        }
    }
    @Test void empateRrfIndependeDaOrdemDeInsercao(){
        var a = new ManifestoKe.Trecho("a.md", 2, 2, "kafka kafka");
        var b = new ManifestoKe.Trecho("a.md", 10, 10, "kafka");
        when(embedding.gerar("kafka")).thenReturn(vetor(0));
        for (boolean inverter : List.of(true, false)) {
            var e = inverter ? inserir("owner/repo", SHA1, List.of(b,a), 0,1)
                             : inserir("owner/repo", SHA1, List.of(a,b), 1,0);
            var r = service.buscar("kafka", e, ServicoRecuperacaoHibrida.Modo.HIBRIDA, 60, 2);
            assertEquals(List.of(2,10), r.stream().map(x -> x.linhaInicio()).toList());
            for (var item : r) assertEquals(1.0/61 + 1.0/62, item.score(), 1e-12);
            jdbc.update("DELETE FROM ke_chunk_v1 WHERE geracao = ?", e.geracao());
            jdbc.update("DELETE FROM ke_snapshot_v1 WHERE geracao = ?", e.geracao());
        }
    }

    @Test void rejeitaVetorInvalidoDoProvedor(){
        var e = fixture();
        when(embedding.gerar("kafka")).thenReturn(new float[1024]);
        assertThrows(IllegalArgumentException.class, () ->
            service.buscar("kafka", e, ServicoRecuperacaoHibrida.Modo.VETORIAL, 60, 2));
    }

    @Test void geracaoAusenteOuIncompletaBloqueia(){
        var e=fixture();
        assertThrows(ServicoRecuperacaoHibrida.SnapshotIndisponivel.class,()->service.buscar("q",
            new EscopoKe("owner/repo",SHA2,e.geracao()),ServicoRecuperacaoHibrida.Modo.LEXICAL,60,5));
        jdbc.update("DELETE FROM ke_chunk_v1 WHERE geracao=? AND linha_inicio=1",e.geracao());
        assertThrows(ServicoRecuperacaoHibrida.SnapshotIndisponivel.class,()->service.buscar("q",e,ServicoRecuperacaoHibrida.Modo.LEXICAL,60,5));
    }
    @Test void adulteracaoDeConteudoMesmoComHashNovoNaoPassa(){
        var e=fixture();
        String falso="configuracao kafka adulterada";
        jdbc.update("UPDATE ke_chunk_v1 SET conteudo=?,conteudo_hash=? WHERE geracao=? AND linha_inicio=15",
            falso,HashesKe.sha256(falso),e.geracao());
        assertThrows(ServicoRecuperacaoHibrida.SnapshotIndisponivel.class,()->service.buscar("kafka",e,ServicoRecuperacaoHibrida.Modo.LEXICAL,60,5));
    }
    @Test void vazioEConsultaLimitada(){
        var e=fixture();
        assertTrue(service.buscar("zebradesconhecida",e,ServicoRecuperacaoHibrida.Modo.LEXICAL,60,5).isEmpty());
        assertThrows(IllegalArgumentException.class,()->service.buscar("a",e,ServicoRecuperacaoHibrida.Modo.LEXICAL,0,5));
    }
}
