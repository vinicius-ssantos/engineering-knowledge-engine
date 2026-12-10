## ADDED Requirements

### Requirement: KE-118 Implementar captura de experiências verificadas pós-tarefa
O Knowledge Engine SHALL satisfazer o escopo de #118 nesta change: Adaptar eventos de resultado de tarefa autorizados (testes e evidências, não relato isolado), registrar falhas e soluções candidatas, separar dados de instruções e restringir promoção ao conhecimento reutilizável.

#### Scenario: Qualificação de KE-118
- **WHEN** o escopo de #118 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures teste falho, resultado falsificado, evento repetido, commit divergente, segredo e prompt injection; promoção determinística somente com evidência requerida; sem mutação de pesos, sem autorização derivada de memória; rollback captura off.

### Requirement: KE-119 Implementar consolidação, contradições e expiração de experiências
O Knowledge Engine SHALL satisfazer o escopo de #119 nesta change: Agrupar experiências equivalentes por procedência, detectar conflitantes e obsoletas, invalidar por revisão/revogação, manter histórico e rollback. Auto-Dream/local LLM apenas candidato qualificado; regras determinísticas primeiro.

#### Scenario: Qualificação de KE-119
- **WHEN** o escopo de #119 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures lição antiga contradita, escopos distintos, exclusão, feedback malicioso e repetição; nenhuma promoção normativa automática; evidência rastreável, retenção e limites, medir custo de consolidação.

### Requirement: KE-120 Integrar recuperação de experiências ao Context Compiler
O Knowledge Engine SHALL satisfazer o escopo de #120 nesta change: Selecionar experiências relevantes por tarefa, compatibilidade de versão e escopo, incluir solução/falha e evidências como sinais não normativos; evitar vazamento de holdout e repetição automática de ações.

#### Scenario: Qualificação de KE-120
- **WHEN** o escopo de #120 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar sem memória vs memória recuperada em tarefas temporais isoladas; medir erros repetidos, qualidade, tokens e custo; testar experiência revogada/obsoleta/incompatível; fallback sem memória.

### Requirement: KE-121 Qualificar memória compartilhada entre consumidores independentes
O Knowledge Engine SHALL satisfazer o escopo de #121 nesta change: Demonstrar experiência registrada por um consumidor e recuperada por outro autorizado, sem dependência de modelo/provedor; promover somente se ganho e isolamento forem demonstrados.

#### Scenario: Qualificação de KE-121
- **WHEN** o escopo de #121 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Dois consumidores autorizados ou NOT_TESTED, teste positivo/negativo de escopo, replay, retenção e revogação; ablação de qualidade e custo por sucesso; backup/restore e desativação, nenhum fine-tuning implícito.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
