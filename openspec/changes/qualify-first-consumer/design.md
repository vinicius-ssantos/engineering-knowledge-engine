# Design — M11: serviço e primeiro consumidor

## Contexto
Empacotar localmente, testar operação, integração real e reproduzir baseline; fechar qualificação somente com evidência. Se consumidor indisponível, manter BLOCKED e avançar trabalho independente.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[deliver-trusted-retrieval](../deliver-trusted-retrieval/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, revisão automatizada independente quando aplicável, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. Revisão independente é automatizada por outra execução/agente ou mecanismo técnico apropriado, com evidência real; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #94 — Empacotar serviço operacional local e diagnóstico de saúde
Entregar execução reprodutível com configuração externa, migrações, perfis, readiness/liveness, diagnóstico de índice/modelo, limites de recursos, timeout, backup/restore e runbook. Opt-in; sem instalar serviços compartilhados sem autorização.

Critérios: Smoke test em ambiente limpo JDK21 e stack fixada; indisponibilidade DB/Ollama sinalizada; restore testado; telemetria sanitizada e limites de RAM/VRAM medidos; não reportar ready quando geração inválida; desligamento/rollback documentados.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/94

### #95 — Integrar primeiro consumidor real via Repo Research/AES
Selecionar piloto autorizado (Repo Research existente ou consumidor AES, sem presumir acesso), adaptar contrato de contexto com proveniência e status de frescor, feature flag e fallback explicitamente degradado. Não criar nova superfície MCP pública por padrão.

Critérios: E2E real consumidor→Gateway/fronteira→KE→contexto usado em tarefa, identidade e escopo verificados, correlação e telemetria; flag off/on, timeout, falha, negação e rollback; nenhuma alegação de integração se somente mock; mudanças em outro repo apenas autorizadas.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/95

### #96 — Qualificar baseline Java e piloto operacional
Executar protocolo #80/#87 em corpus autorizado, preservando histórico; estabelecer manifesto evidências, gates automáticos e SLOs; corrigir README de resultados históricos/estimados. Definir mínimo de operação antes de expor funcionalidades superiores.

Critérios: Reprodução lexical/vetorial/híbrida por trecho e tarefa, p95 por estratégia, custo e recursos, testes independentes e isolamento; comparar sem KE vs piloto; publicar GO/NO-GO/ADIAR no SHA exato; ausência de execução real é NOT_TESTED; nenhuma adoção se falha crítica.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/96
