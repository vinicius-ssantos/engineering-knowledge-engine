## ADDED Requirements

### Requirement: KE-103 Registro de fontes e política de sincronização autorizada
O Knowledge Engine SHALL satisfazer o escopo de #103 nesta change: Cadastrar repos, refs, tipos de conteúdo, dono/escopo, retenção, frequência, limites e estado; opt-in explícito e reconciliação com Git/Gateway; não varrer workspace arbitrariamente.

#### Scenario: Qualificação de KE-103
- **WHEN** o escopo de #103 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures repo revogado, fonte removida, ref alterada, segredo e tipo proibido; inventário auditável sem credencial; operações de registro/listagem e revogação autorizadas; política fail-closed.

### Requirement: KE-104 Implementar ingestão incremental Git e reutilização de embeddings
O Knowledge Engine SHALL satisfazer o escopo de #104 nesta change: Usar Git CLI ou JGit compatível qualificado, diff de árvores/blobs, transformação versionada e cache por conteúdo/modelo/transformador com escopo; resolver adição/remoção/rename e histórico. Reaproveitar #41 #66 #82; não exigir Spring Batch.

#### Scenario: Qualificação de KE-104
- **WHEN** o escopo de #104 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Full scan versus incremental equivalentes por geração; testes de branches divergentes, rename, conteúdo igual com contexto diferente, restart, blobs ausentes, digest alterado; medir chamadas evitadas e custo real; rollback full scan.

### Requirement: KE-105 Implementar eventos, fila durável, reconciliação e publicação atômica
O Knowledge Engine SHALL satisfazer o escopo de #105 nesta change: Consumir eventos autorizados de mudança (polling/reconciliação como fallback), fila persistente e idempotente, geração staging/ativa, retry limitado, fencing quando necessário; sem duplicar executor de agentes ou broker obrigatório.

#### Scenario: Qualificação de KE-105
- **WHEN** o escopo de #105 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Evento duplicado/fora de ordem, crash antes/depois do commit, indisponibilidade, backlog, atualização concorrente, geração incompleta invisível; publicar somente após validação; recuperar ou rollback de geração; revogação imediata no acesso.

### Requirement: KE-106 Entregar frescor, histórico as-of e invalidação de conhecimento
O Knowledge Engine SHALL satisfazer o escopo de #106 nesta change: Expor geração ativa, SHA, atraso observado, estado stale e consulta histórica por revisão; invalidar caches, bundles, relações e memórias afetadas; DAG Git e autorização atual prevalecem.

#### Scenario: Qualificação de KE-106
- **WHEN** o escopo de #106 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures refs divergentes, reindexação, revogação, eventos atrasados, referências antigas; sem cache stale autorizado indevidamente; metas candidatas p95 de atualização ≤5min para mudanças pequenas em ambiente piloto, medir tamanho e condições; recuperação e retenção testadas.

### Requirement: KE-107 Qualificar sincronização contínua em repositórios piloto
O Knowledge Engine SHALL satisfazer o escopo de #107 nesta change: Executar mudanças autorizadas em fixtures e piloto, comparar conteúdo com Git, observar latência de atualização, chamadas de embedding, custo e recuperação; habilitar opt-in por repo após gates.

#### Scenario: Qualificação de KE-107
- **WHEN** o escopo de #107 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: No mínimo dois repos autorizados ou declarar bloqueio, sequência de commits/renames/revogação, zero publicação parcial e divergência de SHA; registrar p50/p95 de frescor, eficiência e rollback; operação não depende de revisão humana.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
