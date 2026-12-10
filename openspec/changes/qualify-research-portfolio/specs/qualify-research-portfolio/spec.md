## ADDED Requirements

### Requirement: KE-36 Segurança, regressão e decisão automatizada GO/NO-GO
O Knowledge Engine SHALL satisfazer o escopo de #36 nesta change: Consolidar resultados A/B/C, ameaças de prompt injection e conteúdo não confiável, segredos, autorização, egress, dependências e rollback; qualificar cada capacidade independentemente. Definir roadmap de implementação apenas para o que demonstrar valor.

#### Scenario: Qualificação de KE-36
- **WHEN** o escopo de #36 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: CI no SHA exato, OpenSpec strict, testes negativos e regressão; zero vazamentos/efeitos duplicados nas fixtures; Recall@10 >= baseline comparável e qualidade não inferior; limiar p95 explicitado antes da execução; relatório de ganhos/limitações e decisão determinística GO/NO-GO por capacidade; sem rollout automático.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
