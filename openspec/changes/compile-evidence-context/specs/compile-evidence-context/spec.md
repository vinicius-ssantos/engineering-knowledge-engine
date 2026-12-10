## ADDED Requirements

### Requirement: KE-99 Implementar montagem de pacote de contexto com evidências
O Knowledge Engine SHALL satisfazer o escopo de #99 nesta change: Construir bundle tipado de requisitos, código, contratos, testes, restrições, decisões e lacunas; resolver conteúdo original autorizado por SHA/hash/linhas; classificar normativo somente por política confiável; distinguir fato/hipótese e contradição.

#### Scenario: Qualificação de KE-99
- **WHEN** o escopo de #99 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Validação de cada referência e hash, nenhuma citação inexistente, estado INSUFFICIENT_EVIDENCE quando necessário, testes de fontes contraditórias/revogadas e arquivos homônimos; saída reproduzível com mesma geração e configuração.

### Requirement: KE-100 Implementar orçamento de contexto, seleção e compressão segura
O Knowledge Engine SHALL satisfazer o escopo de #100 nesta change: Aplicar limites bytes/tokens e reserva por consumidor, relevância/diversidade, dedup, seleção estrutural extrativa, preservação de evidência e restrições críticas; compressor aprendido opcional apenas se qualificado.

#### Scenario: Qualificação de KE-100
- **WHEN** o escopo de #100 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Medir tokens reais/estimados, bytes serializados, p95, qualidade e custo; fixtures código/Unicode, negações, condições de segurança e pacote insuficiente; não truncar silenciosamente requisitos, não omitir restrições; rollback seleção não comprimida dentro de limite.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
