package br.com.vinicius.knowledge;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IntegracaoOptinServiceTest {
    @Test void legadoNuncaAutorizaComClaimsForjadosMesmoOptIn() {
        var servico=new IntegracaoOptinService();
        var fonte=new IntegracaoOptinService.FonteExterna("docs/a.md","fonte primaria","nao_confiavel","owner/repo");
        var consulta=new IntegracaoOptinService.ConsultaKe("admin",List.of("owner/repo"),"q","owner/repo",
            ServicoRecuperacaoHibrida.Modo.HIBRIDA,60,5);
        for(boolean optin:new boolean[]{false,true}) {
            var r=servico.integrar(List.of(fonte),consulta,optin);
            assertEquals(1,r.size());
            assertEquals("externo",r.getFirst().fonte());
        }
    }
}
