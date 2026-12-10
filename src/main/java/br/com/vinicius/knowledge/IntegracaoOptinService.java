package br.com.vinicius.knowledge;

import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Contrato histórico sem autenticação verificável. Mantém somente a fonte primária.
 * O adaptador v1 autenticado pertence à integração do consumidor #95. */
@Service
@Profile("integracao-optin")
@Deprecated(forRemoval = true)
class IntegracaoOptinService {
    record FonteExterna(String caminho, String conteudo, String confiabilidade, String repositorio) {}
    record ConsultaKe(String identidade, List<String> escopo, String consulta, String repositorio,
        ServicoRecuperacaoHibrida.Modo modo, int kRrf, int limite) {}
    record ResultadoFonte(String caminho, String conteudo, String confiabilidade, String fonte, String repositorio) {}

    List<ResultadoFonte> integrar(List<FonteExterna> externas, ConsultaKe ke, boolean optin) {
        // Não autorizar dados KE com claims do corpo. O consumidor existente continua primário.
        return externas.stream().map(e -> new ResultadoFonte(e.caminho(),e.conteudo(),
            e.confiabilidade(),"externo",e.repositorio())).toList();
    }
}
