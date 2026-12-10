## ADDED Requirements

### Requirement: KE-117 Definir contrato interoperável de experiência de engenharia
O Knowledge Engine SHALL satisfazer o escopo de #117 nesta change: Schema independente de provedor para tarefa, tentativa, contexto, resultado, falha, solução candidata, evidências de testes, revisão, escopo, validade e autoria; separar observação, hipótese e fato. Não armazenar chain-of-thought privado.

#### Scenario: Qualificação de KE-117
- **WHEN** o escopo de #117 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Validação de schema, dedup, autorização de escrita/leitura, idempotência e versionamento; ausência de prova não vira sucesso; logs sanitizados, retenção e exclusão; contrato interoperável com AES/Runtime sem duplicar journal.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
