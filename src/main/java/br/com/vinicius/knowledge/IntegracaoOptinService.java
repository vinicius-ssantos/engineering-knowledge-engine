package br.com.vinicius.knowledge;

import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Integração opt-in KE-M4 em Java; equivalente a integrar() em integrar_m4_optin.py.
 * KE é fonte complementar; GitHub é sempre primário.
 * Fallback silencioso: KE indisponível não afeta o consumidor.
 */
@Service
@Profile("integracao-optin")
class IntegracaoOptinService {

    private static final Logger log = LoggerFactory.getLogger(IntegracaoOptinService.class);

    record FonteExterna(String caminho, String conteudo, String confiabilidade, String repositorio) {}

    record ConsultaKe(
        String identidade, List<String> escopo,
        String consulta, String repositorio,
        ServicoRecuperacaoHibrida.Modo modo, int kRrf, int limite
    ) {}

    record ResultadoFonte(String caminho, String conteudo, String confiabilidade, String fonte, String repositorio) {}

    private final ServicoRecuperacaoHibrida recuperacao;

    IntegracaoOptinService(ServicoRecuperacaoHibrida recuperacao) {
        this.recuperacao = recuperacao;
    }

    /**
     * Combina resultados externos com KE (opt-in).
     * Se optin=false ou exceção: retorna apenas fontes externas, sem erro visível.
     */
    List<ResultadoFonte> integrar(List<FonteExterna> externas, ConsultaKe ke, boolean optin) {
        Set<String> vistos = new LinkedHashSet<>();
        List<ResultadoFonte> resultado = new ArrayList<>();

        for (var e : externas) {
            vistos.add(e.caminho());
            resultado.add(new ResultadoFonte(e.caminho(), e.conteudo(), e.confiabilidade(), "externo", e.repositorio()));
        }

        if (!optin) return resultado;

        try {
            var chunks = recuperacao.buscar(ke.consulta(), ke.repositorio(), ke.modo(), ke.kRrf(), ke.limite());
            for (var c : chunks) {
                if (!vistos.contains(c.caminho())) {
                    vistos.add(c.caminho());
                    var filtrado = FiltroSegredos.aplicar(c.conteudo());
                    resultado.add(new ResultadoFonte(c.caminho(), filtrado.texto(), "nao_confiavel", "ke", c.repositorio()));
                }
            }
        } catch (Exception e) {
            log.debug("KE indisponível, usando apenas fontes externas: {}", e.getMessage());
        }

        return resultado;
    }
}
