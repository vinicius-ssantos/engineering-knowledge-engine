## ADDED Requirements

### Requirement: KE-97 Definir Task Context Contract e taxonomia de tarefas
O Knowledge Engine SHALL satisfazer o escopo de #97 nesta change: Contrato tipado para bug, feature, review, análise de impacto e teste: intenção, requisitos, repo/ref/SHA permitido, identidade autenticada, capacidade do consumidor, orçamento, lacunas, evidências e status. Contexto não é ordem de execução.

#### Scenario: Qualificação de KE-97
- **WHEN** o escopo de #97 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Schema versionado e testes de compatibilidade, campos obrigatórios, rejeição de escopo forjado, revisão indisponível e orçamento inválido; exemplos por tarefa; contratos sem dependência de provedor; sem autoridade de escrita.

### Requirement: KE-98 Implementar planejamento determinístico de recuperação por tarefa
O Knowledge Engine SHALL satisfazer o escopo de #98 nesta change: Orquestrar busca de requisitos, ADRs, contratos, símbolos, testes e restrições com adaptadores da recuperação corrigida; regra/heurística antes de LLM, expansão limitada e decomposição opcional; registrar o porquê de cada consulta.

#### Scenario: Qualificação de KE-98
- **WHEN** o escopo de #98 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures com consultas simples/compostas, limite fan-out, dedup por identidade, escopo em cada busca, deadline, tratamento de contradição e falta de evidência; comparar seleção contra consulta única; nenhum loop ilimitado.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
