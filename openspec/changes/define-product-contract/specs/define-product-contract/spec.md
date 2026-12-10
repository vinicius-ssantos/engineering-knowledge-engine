## ADDED Requirements

### Requirement: KE-91 Definir contrato de produto, OpenSpec e critérios de operação
O Knowledge Engine SHALL satisfazer o escopo de #91 nesta change: Formalizar o serviço de conhecimento orientado a tarefas, identidade de fonte, geração, API versionada, escopo e estados de degradação. Resolver conflito de limiares e critérios históricos; registrar ADRs de fronteira e plano de rollback. Não duplicar #27 e #80: consumir suas evidências.

#### Scenario: Qualificação de KE-91
- **WHEN** o escopo de #91 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: OpenSpec validado; matriz capacidade→requisito→teste; contratos e SLOs pré-registrados; correlação de evidência ao SHA; limites de responsabilidade com Gateway, AES, Runtime e Git Authority; sem requisitos dependentes de framework específico.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
