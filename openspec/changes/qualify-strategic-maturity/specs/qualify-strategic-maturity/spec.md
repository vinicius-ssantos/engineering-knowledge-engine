## ADDED Requirements

### Requirement: KE-125 Executar benchmark estratégico independente de produtividade
O Knowledge Engine SHALL satisfazer o escopo de #125 nesta change: Aplicar #87 em comparação pareada sem KE/baseline/KE evoluído; tarefas bug/feature/review/teste/impacto, dev e holdout separados, custos de preparação, todas tentativas, qualidade, precisão/frescor e incerteza. Não usar nota como métrica experimental.

#### Scenario: Qualificação de KE-125
- **WHEN** o escopo de #125 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Piloto ≥12 tarefas e expansão conforme variabilidade; metas candidatas ≥90% recall por trecho, 100% revisão e referências nas fixtures, ≥30% redução tokens, ≥40% chamadas de descoberta, ≥20% tempo, taxa de conclusão superior à sem KE; fixar limiares/margens antes do ensaio, reportar falhas e IC; zero vazamento nas fixtures, sem claim quando desconhecido.

### Requirement: KE-126 Gate de maturidade 9,5, release qualificada e plano de evolução
O Knowledge Engine SHALL satisfazer o escopo de #126 nesta change: Consolidar entregas, evidências SHA, OpenSpec/ADRs, critérios de segurança, métricas de valor, adoção e operação; avaliar rubrica de propósito/utilidade/eficiência/eficácia/maturidade/integração. Fechar milestones somente se critérios satisfeitos ou disposição justificada, não por contagem.

#### Scenario: Qualificação de KE-126
- **WHEN** o escopo de #126 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Relatório reproduzível com PASS/FAIL/BLOCKED/NOT_TESTED por capacidade, decisão GO/NO-GO/ADIAR e versão qualificada, rollback e gaps; nenhum GO se segurança, procedência, teste real ou qualidade mandatória falhar; nota 9,5 apenas avaliação qualitativa sustentada, nunca garantida.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
