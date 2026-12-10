## ADDED Requirements

### Requirement: KE-122 Definir matriz de adoção e rollout multirrepositório
O Knowledge Engine SHALL satisfazer o escopo de #122 nesta change: Planejar consumidores AES, Gateway/Repo Research, Runtime, Workspace, Git Authority e aplicativos piloto, distinguindo integração real de recomendação; contratos, opt-in, migração e ownership por repo. Sem alterar outros repos sem autorização.

#### Scenario: Qualificação de KE-122
- **WHEN** o escopo de #122 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Matriz consumidor→caso→contrato→evidência→responsável; pelo menos dois consumidores e três repos autorizados como meta piloto, não alegar se bloqueado; compatibilidade, feature flags, rollback e telemetria real.

### Requirement: KE-123 Implementar otimizações econômicas selecionadas por evidência
O Knowledge Engine SHALL satisfazer o escopo de #123 nesta change: Selecionar somente candidatos GO das pesquisas #33/#38/#41/#51–55/#68–72/#88–90; otimizar ranking, cache, embeddings, contexto e modelos em ablações; manter seletor econômico externo como autoridade.

#### Scenario: Qualificação de KE-123
- **WHEN** o escopo de #123 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Medir custo total por sucesso, recursos, tokens, chamadas, cache e latência com holdout e limites pré-fixados; zero chamadas pagas não autorizadas; rollback individual e NO-GO para tecnologia sem ganho incremental.

### Requirement: KE-124 Qualificar escalabilidade, resiliência e operação contínua
O Knowledge Engine SHALL satisfazer o escopo de #124 nesta change: Testar carga representativa de repos/consultas e concorrência, fila, p95/p99, RAM/VRAM/disco, disponibilidade, backup/restore, degradação e recuperação; SLOs por operação e alertas sanitizados. Sem infraestrutura nova obrigatória.

#### Scenario: Qualificação de KE-124
- **WHEN** o escopo de #124 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Teste de carga pré-registrado, falha DB/modelo/eventos, revogação, restauração, limpeza, limites de recursos e custo; registro de saturação e recuperação; não confundir CI com produção; manter rollback e runbook.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
