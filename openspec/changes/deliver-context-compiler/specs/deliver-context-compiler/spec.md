## ADDED Requirements

### Requirement: KE-101 Expor operação prepare_task_context e integrar bundle ao agente
O Knowledge Engine SHALL satisfazer o escopo de #101 nesta change: Disponibilizar contrato versionado no serviço e adaptador do consumidor existente; suportar reconsulta de evidências por identificador, frescor e feedback de insuficiência; sem inventar endpoint existente ou criar serviço público.

#### Scenario: Qualificação de KE-101
- **WHEN** o escopo de #101 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Tarefa ponta a ponta consumindo bundle real no agente piloto; contrato e autorização, status explícitos, timeout e fallback; telemetria de chamadas de descoberta, tokens e uso do pacote; compatibilidade com API antiga e feature flag.

### Requirement: KE-102 Qualificar Context Compiler em tarefas reais
O Knowledge Engine SHALL satisfazer o escopo de #102 nesta change: Comparar sem KE, busca atual corrigida e pacote orientado a tarefa. Pré-registrar métricas por bug/feature/review/teste, selecionar corpus e testes independentes, avaliar suficiência e abstention; não depender de recursos opcionais de M14–16.

#### Scenario: Qualificação de KE-102
- **WHEN** o escopo de #102 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Piloto #87 com tarefas estratificadas; qualidade não inferior a baseline dentro de margem definida e redução de descoberta/contexto mensurada; zero vazamento; decisão por tarefa/capacidade; preservar amostras falhas e custos totais; rollback para busca simples.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
