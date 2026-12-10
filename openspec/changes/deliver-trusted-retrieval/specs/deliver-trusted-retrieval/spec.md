## ADDED Requirements

### Requirement: KE-92 Entregar recuperação correta por trecho, revisão e ranking
O Knowledge Engine SHALL satisfazer o escopo de #92 nesta change: Implementar correções qualificadas de #39/#61: identidade de chunk, consulta SQL válida, ranking explícito, desempate determinístico, retorno do trecho encontrado e score, seleção de revisão e configuração vetorial/lexical coerente. Usar melhor estratégia medida, não híbrido obrigatório.

#### Scenario: Qualificação de KE-92
- **WHEN** o escopo de #92 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: PostgreSQL/pgvector real em ambiente isolado; corpus com mesmo caminho em revisões distintas, match no meio do arquivo, empates e ausência de resultado; zero mistura de SHA, consultas válidas, score/ranking preservado; comparar baseline e rollback por perfil.

### Requirement: KE-93 Entregar fronteira de autorização, snapshot e egress confiáveis
O Knowledge Engine SHALL satisfazer o escopo de #93 nesta change: Implementar controles qualificados de #46/#66/#67/#74: identidade autenticada, autorização por repo/SHA, manifesto Git e geração imutável, rejeição de revogação, segredo e dados não autorizados; credenciais de menor privilégio e limites de entrada/saída. Não ampliar permissões nem substituir Gateway.

#### Scenario: Qualificação de KE-93
- **WHEN** o escopo de #93 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes negativos de identidade forjada, path traversal, symlink, SHA divergente, corrida de revogação, cache, logs, prompt injection e limite serializado; zero vazamento nas fixtures; evidência de autenticação fim a fim e leitura de blobs exatos; fallback não contorna negação.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
