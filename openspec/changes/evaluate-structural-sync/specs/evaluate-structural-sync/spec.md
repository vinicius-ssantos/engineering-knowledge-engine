## ADDED Requirements

### Requirement: KE-63 GraphRAG e grafo de dependências de engenharia
O Knowledge Engine SHALL satisfazer o escopo de #63 nesta change: Avaliar DocumentRetriever personalizado para combinar busca híbrida com relações verificáveis entre símbolos Java, interfaces, chamadas, testes, ADRs, OpenSpec e serviços. Extrair arestas deterministicamente de AST e referências explícitas; distinguir relações inferidas. Começar com tabelas e CTEs recursivas PostgreSQL; avaliar Neo4j somente se houver lacuna medida.

#### Scenario: Qualificação de KE-63
- **WHEN** o escopo de #63 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Corpus rotulado com relações e consultas de impacto multi-hop; comparar RAG sem grafo/com grafo (Recall@10 por trecho, precisão das arestas, qualidade de análise de impacto, tokens, p95); limitar profundidade, fan-out e ciclos; escopo autorizado e SHA em todos os nós/arestas, sem travessia entre repos não autorizados. Nenhum banco novo obrigatório. Relacionadas #29 #31 #35 #39 #40 #46.

### Requirement: KE-82 Spring Batch 6.1 para ingestão reiniciável e gerações atômicas
O Knowledge Engine SHALL satisfazer o escopo de #82 nesta change: Spring Batch 6.1 GA (19/11/2026) oferece jobs reiniciáveis, JobRepository JDBC e processamento por chunks. IngestaoCorpusRunner itera inventário e lê workspace; ServicoIngestao calcula vetor antes de INSERT ON CONFLICT; contador de indexados cresce mesmo se insert não ocorrer. Avaliar Spring Batch como alternativa ao runner ou mecanismo Java simples para ingestões locais, não como orquestrador de agentes.

#### Scenario: Qualificação de KE-82
- **WHEN** o escopo de #82 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar runner corrigido vs Spring Batch com JobParameters repo/SHA/digest/versão e JobRepository persistente, etapas validar manifesto→extrair→embedding→persistir geração→publicar. Simular falha antes/depois de commit e resposta do modelo, concorrência, restart e cancelamento; nenhum índice parcial visível, contabilizar inseridos/ignorados/reprocessados, medir chamadas repetidas, RAM/VRAM, throughput e duração; evitar transação longa envolvendo inferência. Rollback para runner opt-in, sem substituir checkpoints de agentes. GO só se ganho em retomada/manutenção justificar dependência. Relacionadas #41 #61 #66 #71 #79.

### Requirement: KE-83 Eventos transacionais de conhecimento e invalidação confiável
O Knowledge Engine SHALL satisfazer o escopo de #83 nesta change: Avaliar Spring Modulith Event Publication Registry para eventos de geração publicada, revisão revogada e cache invalidado, mantendo PostgreSQL e sem broker obrigatório. Comparar atualização síncrona/transacional simples, outbox local e registry. Não confundir republicação com exactly-once ou substituir journal operacional.

#### Scenario: Qualificação de KE-83
- **WHEN** o escopo de #83 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures de falha entre commit e entrega, eventos repetidos/fora de ordem, revogação e consumidor indisponível; aplicar idempotência por ID/geração, versão monotônica e autorização atual, evitar cache stale após revogação mesmo se consumidor atrasar, medir atraso, backlog, custo e recuperação. Não enviar código/segredos em eventos; rollback para caminho síncrono. GO se consistência observável e custo de manutenção melhores. Relacionadas #32 #34 #46 #66 #70 #77.

### Requirement: KE-84 Arquitetura modular verificável com Spring Modulith
O Knowledge Engine SHALL satisfazer o escopo de #84 nesta change: A árvore Java atual concentra os componentes no pacote br.com.vinicius.knowledge. Com as novas capacidades, avaliar módulos internos (ingestão, recuperação, evidência, segurança, inferência, qualificação), sem dividir em microserviços. Spring Modulith permite verificar ciclos e acesso às APIs de módulos; comparar ArchUnit e testes Java simples.

#### Scenario: Qualificação de KE-84
- **WHEN** o escopo de #84 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Propor contratos e dependências antes de refatorar; verificar ciclos, acessos a internos e separação leitura/escrita, segurança e inferência opt-in; testes de módulos e documentação de relações, startup, build, complexidade, regressão; manter APIs existentes e rollback em pequenos commits. GO se reduzir acoplamento demonstrável sem arquitetura excessiva; não impor framework por conveniência. Relacionadas #27 #35 #59 #67.

### Requirement: KE-85 OpenRewrite LST e análise semântica tipada de código Java
O Knowledge Engine SHALL satisfazer o escopo de #85 nesta change: Avaliar OpenRewrite Lossless Semantic Trees e type attribution como complemento ou alternativa ao JavaParser/AST de #40/#63. Resolver referências de tipos e métodos sobre classpath fixado, identificar mudanças de APIs, dependências e consumidores; não confundir referências estáticas com chamadas efetivamente observadas.

#### Scenario: Qualificação de KE-85
- **WHEN** o escopo de #85 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar AST simples e LST em fixtures com overload, genéricos, interfaces, símbolos homônimos, código incompleto e dependências ausentes; registrar resolvidos/desconhecidos, precisão/cobertura, tempo, RAM, impacto nos resultados GraphRAG e procedência SHA/linhas. Começar somente leitura; receitas de transformação apenas como propostas/diffs em sandbox próprio, sem editar repos consumidores automaticamente. Confirmar licença e versões dos artefatos, rollback para AST. GO por benefício incremental. Relacionadas #40 #63 #64 #65 #78.

### Requirement: KE-86 Recuperação temporal e histórico verificável de conhecimento
O Knowledge Engine SHALL avaliar recuperacao temporal por snapshot Git autorizado, geracao ativa e validade explicita, sem inferir ancestralidade por timestamp. A revogacao atual prevalece sobre o historico.

#### Scenario: Qualificação de KE-86
- **WHEN** o escopo de #86 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar snapshot explícito vs seleção por geração ativa e histórico temporal; fixtures com branches divergentes, cherry-pick, alteração retroativa, revogação, reindexação, lacunas/intervalos sobrepostos e relógio divergente. Nenhuma recuperação de conteúdo revogado, mesmo em consulta histórica. Medir precisão da revisão, p95, storage, retenção e custo de migração. GO se resolver consultas históricas/impacto sem degradar autorização ou baseline. Rollback para snapshot explícito. Dependências #39 #46 #66 #70 #80 #83.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
