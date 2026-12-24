# Design — Pesquisa: disposição das capacidades

## Contexto
Consolidar GO/NO-GO/ADIAR por capacidade, sem exigir adoção integral nem bloquear entregas por pesquisa não pertinente.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[evaluate-spring-ai-agent-integration](../evaluate-spring-ai-agent-integration/proposal.md), [evaluate-trusted-retrieval](../evaluate-trusted-retrieval/proposal.md), [evaluate-context-retrieval-techniques](../evaluate-context-retrieval-techniques/proposal.md), [evaluate-agent-interoperability](../evaluate-agent-interoperability/proposal.md), [evaluate-economic-inference](../evaluate-economic-inference/proposal.md), [evaluate-engineering-memory](../evaluate-engineering-memory/proposal.md), [evaluate-structural-sync](../evaluate-structural-sync/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #36 — Segurança, regressão e decisão automatizada GO/NO-GO
Consolidar resultados A/B/C, ameaças de prompt injection e conteúdo não confiável, segredos, autorização, egress, dependências e rollback; qualificar cada capacidade independentemente. Definir roadmap de implementação apenas para o que demonstrar valor.

Critérios: CI no SHA exato, OpenSpec strict, testes negativos e regressão; zero vazamentos/efeitos duplicados nas fixtures; Recall@10 >= baseline comparável e qualidade não inferior; limiar p95 explicitado antes da execução; relatório de ganhos/limitações e decisão determinística GO/NO-GO por capacidade; sem rollout automático.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/36
