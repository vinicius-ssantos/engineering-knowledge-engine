## ADDED Requirements

### Requirement: KE-32 Memória de engenharia e cache com procedência
O Knowledge Engine SHALL satisfazer o escopo de #32 nesta change: Avaliar histórico de soluções verificadas, ADRs, issues/PRs e cache por identidade autorizada, repo, SHA e versão de índice; distinguir memória semântica de sessão/checkpoint operacional.

#### Scenario: Qualificação de KE-32
- **WHEN** o escopo de #32 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes de invalidação por revisão, isolamento de permissões, ausência de credenciais, fontes contraditórias e expiração; memória conversacional não substitui evidências; medir hit rate e redução de contexto.

### Requirement: KE-47 Auto-Dream e consolidação de conhecimento
O Knowledge Engine SHALL satisfazer o escopo de #47 nesta change: Avaliar projeto comunitário Spring AI Agent Utils e mecanismo Auto-Dream se disponível; extrair candidatos de tarefas concluídas e evidências qualificadas, sem promover memória gerada a fonte normativa automaticamente.

#### Scenario: Qualificação de KE-47
- **WHEN** o escopo de #47 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Proveniência SHA, deduplicação, invalidação, contradições, retenção, qualidade e custo; testes de envenenamento e isolamento; validação determinística antes da promoção. Relacionadas #32 e KE-M7-20.

### Requirement: KE-60 Multimodal RAG para evidências e diagramas
O Knowledge Engine SHALL satisfazer o escopo de #60 nesta change: Avaliar ingestão de PDFs, diagramas, capturas de UX/UI e gráficos; comparar extração textual, descrições e embeddings multimodais quando suportados, preservando originais.

#### Scenario: Qualificação de KE-60
- **WHEN** o escopo de #60 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Corpus visual autorizado e rotulado, hashes/página/região, precisão e recuperação, limites de tamanho e custo; testar conteúdo visual malicioso, segredos e isolamento; nenhuma descrição gerada vira evidência normativa sem validação. Relacionadas #32 #40 #46.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
