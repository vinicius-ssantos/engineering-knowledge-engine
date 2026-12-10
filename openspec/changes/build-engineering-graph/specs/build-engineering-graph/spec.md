## ADDED Requirements

### Requirement: KE-108 Definir modelo de grafo e proveniência multirrepositório
O Knowledge Engine SHALL satisfazer o escopo de #108 nesta change: Modelo versionado de nós/arestas: repo, SHA, arquivo, símbolo, requisito, ADR, contrato, teste, consumidor; tipos de relação, confiança, observado/inferido/desconhecido. PostgreSQL primeiro.

#### Scenario: Qualificação de KE-108
- **WHEN** o escopo de #108 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Schema e migrações reversíveis; cada relação tem fonte e versão; consultas autorizadas e limites de travessia; impedir mistura de revisões; fixtures ciclo, homônimos, relação ambígua e revogação.

### Requirement: KE-109 Implementar extração de símbolos e dependências de código
O Knowledge Engine SHALL satisfazer o escopo de #109 nesta change: Extrair classes, métodos, interfaces, imports, dependências e referências com AST/SCIP/LST qualificados; caminhos não resolvidos explicitamente desconhecidos; sem execução arbitrária de build do repo.

#### Scenario: Qualificação de KE-109
- **WHEN** o escopo de #109 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Corpus Java com overload, generics, interfaces, código incompleto; medir precisão/cobertura de arestas e custo; hashes e linhas verificados; fallback textual; sem declarar call graph completo por análise estática.

### Requirement: KE-110 Implementar inteligência de contratos e consumidores
O Knowledge Engine SHALL satisfazer o escopo de #110 nesta change: Extrair contratos REST/OpenAPI, MCP tool schemas, eventos/JSON Schema e dependências declaradas em repos autorizados; relacionar produtor/consumidor por evidência, versão e compatibilidade. Sem chamada externa não autorizada.

#### Scenario: Qualificação de KE-110
- **WHEN** o escopo de #110 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures de mudança de schema, nome, tipo, obrigatoriedade, versão, endpoint e consumidor desconhecido; precisão/cobertura e desconhecidos reportados; detectar referências sem inventar dependências; rollback extratores opcionais.

### Requirement: KE-111 Relacionar requisitos, ADRs, OpenSpec e testes a implementações
O Knowledge Engine SHALL satisfazer o escopo de #111 nesta change: Extrair links declarados e relações verificáveis; distinguir requisito vigente/proposto/superado e evidência de teste, produzir mapa de cobertura e contradições. Não promover texto recuperado a política.

#### Scenario: Qualificação de KE-111
- **WHEN** o escopo de #111 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures requisito sem implementação, teste sem requisito, ADR superado, links quebrados e conflitantes; classificação e proveniência determinísticas quando possível; inferências rotuladas, nenhuma autorização gerada por modelo.

### Requirement: KE-112 Integrar GraphRAG e inteligência arquitetural ao Context Compiler
O Knowledge Engine SHALL satisfazer o escopo de #112 nesta change: Implementar recuperação por relações e multi-hop limitada; combinar lexical/vetorial e grafo em ablação; usar restrições e contratos versionados no bundle, com fontes originais.

#### Scenario: Qualificação de KE-112
- **WHEN** o escopo de #112 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Consultas de impacto, arquitetura e símbolos em holdout; medir precisão de arestas, recall de evidências, p95, tokens e tarefa #87; testar ciclos, fan-out, revalidação de escopo/revogação; fallback sem grafo.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
