## ADDED Requirements

### Requirement: KE-113 Implementar Semantic Change Set por revisão e PR
O Knowledge Engine SHALL satisfazer o escopo de #113 nesta change: Comparar base/head fixados, diffs Git, símbolos e contratos, distinguir mudanças textuais, estruturais e semânticas candidatas. Não executar ou modificar código do consumidor.

#### Scenario: Qualificação de KE-113
- **WHEN** o escopo de #113 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures mudança de corpo, assinatura, rename, remoção, schema, config e mudança não classificável; evidências por SHA/linha, comparação determinística e sinalização de incerteza; teste de ref movida.

### Requirement: KE-114 Implementar análise de impacto multirrepositório e compatibilidade
O Knowledge Engine SHALL satisfazer o escopo de #114 nesta change: Percorrer dependências verificadas a partir de Change Set, classificar impacto direto/transitivo/potencial/desconhecido e contratos incompatíveis; reportar lacunas e consumidores não indexados, sem declarar seguro por ausência de arestas.

#### Scenario: Qualificação de KE-114
- **WHEN** o escopo de #114 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Corpus de mudanças e consumidores conhecidos/ambíguos; medir recall de impacto, precisão e falsos negativos; autorização por nó, limites, evidências; mudanças de contrato não qualificadas bloqueiam conclusão de compatibilidade, não decidem merge.

### Requirement: KE-115 Implementar Test Intelligence e seleção conservadora de testes
O Knowledge Engine SHALL satisfazer o escopo de #115 nesta change: Relacionar teste→símbolo→requisito com links/coverage autorizada quando disponível; sugerir testes relevantes, faltantes e suites completas quando cobertura desconhecida. Executor continua autoridade de execução.

#### Scenario: Qualificação de KE-115
- **WHEN** o escopo de #115 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures teste indireto, integração, configuração, cobertura ausente e mudança ampla; comparar seleção com suíte completa, zero falha conhecida perdida nas fixtures; medir redução de tempo e falsos negativos; não dispensar gates obrigatórios.

### Requirement: KE-116 Entregar relatório de impacto e risco arquitetural para agentes
O Knowledge Engine SHALL satisfazer o escopo de #116 nesta change: Contrato estruturado de relatório com mudança, componentes afetados, testes, ADRs/restrições, risco, evidências e limitações; integrar em revisão/planejamento via consumidor existente; não substituir Git Authority.

#### Scenario: Qualificação de KE-116
- **WHEN** o escopo de #116 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: E2E PR/tarefa autorizada→relatório→consumidor; validação de referências, riscos com incerteza, caso sem dados, revogação, compatibilidade e rollback; comparar utilidade e custo com análise manual/sem KE.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
