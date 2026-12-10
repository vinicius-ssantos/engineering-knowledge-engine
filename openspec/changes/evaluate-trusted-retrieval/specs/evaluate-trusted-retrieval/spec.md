## ADDED Requirements

### Requirement: KE-39 Recuperação por chunk e correção do ranking atual
O Knowledge Engine SHALL satisfazer o escopo de #39 nesta change: Auditar ServicoRecuperacaoHibrida: seleção do primeiro chunk por caminho, score 0.0, FTS sem ORDER BY, DISTINCT com distância vetorial, empate RRF e filtro de commit. Corrigir apenas após reprodução e testes; preservar API e procedência.

#### Scenario: Qualificação de KE-39
- **WHEN** o escopo de #39 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes reais PostgreSQL/pgvector; consulta cujo trecho relevante está no meio do arquivo; ranking estável e score rastreável, isolamento por repo/SHA/modelo, casos de múltiplas revisões e regressão da baseline #29. Distinguir métrica por arquivo e por trecho.

### Requirement: KE-46 Segurança e isolamento de memória/cache e API
O Knowledge Engine SHALL satisfazer o escopo de #46 nesta change: Revisar identidade/escopo/reposNormativos fornecidos no corpo do ContextoApiController e fronteira autenticada do Gateway; validar prevenção de cache poisoning, acesso cross-tenant, prompt injection e egress por bytes/tokens. Verificar advisory CVE-2026-59417 e versão afetada/corrigida em fonte oficial antes de concluir exposição.

#### Scenario: Qualificação de KE-46
- **WHEN** o escopo de #46 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes negativos com identidade/escopo forjados, acesso direto, revogação, cache segregado por identidade/escopo/repo/SHA/versão, telemetria sanitizada, fail-closed e limites por destino; nenhum segredo ou conteúdo não autorizado em fixtures. Bloqueia adoção externa; não presumir vulnerabilidade explorável sem verificar fronteira. Relacionadas #32 #35 #36.

### Requirement: KE-66 Ingestão imutável e integridade de snapshots Git SHA
O Knowledge Engine SHALL satisfazer o escopo de #66 nesta change: Auditar IngestaoCorpusRunner: lê commit do inventário, mas Files.readString do workspace sem verificação explícita de correspondência no método observado. Confirmar controles externos; avaliar leitura de objetos Git na revisão solicitada, identidade do repo, hash SHA-256 do conteúdo, manifesto e publicação atômica de gerações com rollback.

#### Scenario: Qualificação de KE-66
- **WHEN** o escopo de #66 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Reproduzir inventário A com workspace B/dirty em fixture; rejeitar divergências, SHA inexistente, path traversal, symlink, repo incorreto e falha parcial; verificar hash e conteúdo contra objeto Git; nenhuma geração incompleta visível; recuperação/rollback e logs fiéis de indexação. Relacionadas #29 #39 #41 #46 #61. Não presumir que inconsistência ocorreu em produção.

### Requirement: KE-67 VectorStoreRetriever e segregação de permissões
O Knowledge Engine SHALL satisfazer o escopo de #67 nesta change: Avaliar interface de recuperação somente leitura do Spring AI, confirmar API real; separar contratos Java e credenciais do banco (consulta SELECT, ingestão escrita delimitada, migração separada), sem substituir autorização de escopo. Auditar IntegracaoOptinService e deduplicação por caminho/repo/SHA.

#### Scenario: Qualificação de KE-67
- **WHEN** o escopo de #67 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures com consulta tentando mutação, escrita fora de escopo, revogação, falha de autenticação, caminhos iguais em repos distintos, fallback e procedência; comprovar restrições no PostgreSQL real; sem ampliar permissões nem confiar apenas no tipo Java. Relacionadas #32 #35 #46 #61.

### Requirement: KE-74 ToolContext e identidade autenticada nas ferramentas
O Knowledge Engine SHALL satisfazer o escopo de #74 nesta change: Avaliar ToolContext do Spring AI para transportar identidade, escopo, revisão, correlação e orçamento provenientes de fronteira confiável sem incluí-los no schema de argumentos do LLM. Separar parâmetros de busca não confiáveis dos atributos autoritativos. Revisar ContextoApiController e IntegracaoOptinService sem presumir falha explorável.

#### Scenario: Qualificação de KE-74
- **WHEN** o escopo de #74 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures com identidade/escopo forjados, contexto ausente, manipulação de parâmetros, chamadas concorrentes e revogação; falha fechada, revalidação no serviço proprietário, sem segredo em prompt/log/resultado. Demonstrar que ToolContext não autentica por si só. Relacionadas #35 #42 #46 #57 #67.

### Requirement: KE-79 Ingestão segura de documentos e limites de processamento
O Knowledge Engine SHALL satisfazer o escopo de #79 nesta change: Avaliar leitores Spring AI/Tika/PDF e dependências transitivas somente após verificar advisories e versões afetadas/corrigidas em fontes oficiais (candidatos CVE-2026-59337/59338/59339/59340/59361/59417). Identificar exposição real do projeto; incluir limites de tipo, tamanho, páginas, tempo, memória, recursão, descompressão e caminhos.

#### Scenario: Qualificação de KE-79
- **WHEN** o escopo de #79 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures sintéticas seguras de documentos malformados, conteúdo compactado excessivo, tipo não permitido, parser timeout, falha parcial e metadados não confiáveis; isolamento e cleanup, sem exposição de segredos ou publicação parcial; SBOM/dependências e evidência de patch, sem alegar vulnerabilidade sem confirmar uso/versão. Relacionadas #40 #46 #60 #61 #66 #70.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
