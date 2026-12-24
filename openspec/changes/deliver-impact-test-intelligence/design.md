# Design — M15: impacto e testes

## Contexto
Change Set, impacto e compatibilidade, seleção conservadora de testes e relatório integrado; incerteza explícita, sem substituir merge/executor.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[build-engineering-graph](../build-engineering-graph/proposal.md), [deliver-context-compiler](../deliver-context-compiler/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #113 — Implementar Semantic Change Set por revisão e PR
Comparar base/head fixados, diffs Git, símbolos e contratos, distinguir mudanças textuais, estruturais e semânticas candidatas. Não executar ou modificar código do consumidor.

Critérios: Fixtures mudança de corpo, assinatura, rename, remoção, schema, config e mudança não classificável; evidências por SHA/linha, comparação determinística e sinalização de incerteza; teste de ref movida.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/113

### #114 — Implementar análise de impacto multirrepositório e compatibilidade
Percorrer dependências verificadas a partir de Change Set, classificar impacto direto/transitivo/potencial/desconhecido e contratos incompatíveis; reportar lacunas e consumidores não indexados, sem declarar seguro por ausência de arestas.

Critérios: Corpus de mudanças e consumidores conhecidos/ambíguos; medir recall de impacto, precisão e falsos negativos; autorização por nó, limites, evidências; mudanças de contrato não qualificadas bloqueiam conclusão de compatibilidade, não decidem merge.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/114

### #115 — Implementar Test Intelligence e seleção conservadora de testes
Relacionar teste→símbolo→requisito com links/coverage autorizada quando disponível; sugerir testes relevantes, faltantes e suites completas quando cobertura desconhecida. Executor continua autoridade de execução.

Critérios: Fixtures teste indireto, integração, configuração, cobertura ausente e mudança ampla; comparar seleção com suíte completa, zero falha conhecida perdida nas fixtures; medir redução de tempo e falsos negativos; não dispensar gates obrigatórios.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/115

### #116 — Entregar relatório de impacto e risco arquitetural para agentes
Contrato estruturado de relatório com mudança, componentes afetados, testes, ADRs/restrições, risco, evidências e limitações; integrar em revisão/planejamento via consumidor existente; não substituir Git Authority.

Critérios: E2E PR/tarefa autorizada→relatório→consumidor; validação de referências, riscos com incerteza, caso sem dados, revogação, compatibilidade e rollback; comparar utilidade e custo com análise manual/sem KE.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/116
