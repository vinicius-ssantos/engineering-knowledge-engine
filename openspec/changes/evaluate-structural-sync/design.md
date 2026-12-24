# Design — Pesquisa: ingestão, arquitetura e grafo

## Contexto
Comparar sync, eventos, temporalidade, modularidade e relações estruturais; PostgreSQL e Java simples como alternativas; sem infraestrutura obrigatória.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #63 — GraphRAG e grafo de dependências de engenharia
Avaliar DocumentRetriever personalizado para combinar busca híbrida com relações verificáveis entre símbolos Java, interfaces, chamadas, testes, ADRs, OpenSpec e serviços. Extrair arestas deterministicamente de AST e referências explícitas; distinguir relações inferidas. Começar com tabelas e CTEs recursivas PostgreSQL; avaliar Neo4j somente se houver lacuna medida.

Critérios: Corpus rotulado com relações e consultas de impacto multi-hop; comparar RAG sem grafo/com grafo (Recall@10 por trecho, precisão das arestas, qualidade de análise de impacto, tokens, p95); limitar profundidade, fan-out e ciclos; escopo autorizado e SHA em todos os nós/arestas, sem travessia entre repos não autorizados. Nenhum banco novo obrigatório. Relacionadas #29 #31 #35 #39 #40 #46.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/63

### #82 — Spring Batch 6.1 para ingestão reiniciável e gerações atômicas
Spring Batch 6.1 GA (19/11/2026) oferece jobs reiniciáveis, JobRepository JDBC e processamento por chunks. IngestaoCorpusRunner itera inventário e lê workspace; ServicoIngestao calcula vetor antes de INSERT ON CONFLICT; contador de indexados cresce mesmo se insert não ocorrer. Avaliar Spring Batch como alternativa ao runner ou mecanismo Java simples para ingestões locais, não como orquestrador de agentes.

Critérios: Comparar runner corrigido vs Spring Batch com JobParameters repo/SHA/digest/versão e JobRepository persistente, etapas validar manifesto→extrair→embedding→persistir geração→publicar. Simular falha antes/depois de commit e resposta do modelo, concorrência, restart e cancelamento; nenhum índice parcial visível, contabilizar inseridos/ignorados/reprocessados, medir chamadas repetidas, RAM/VRAM, throughput e duração; evitar transação longa envolvendo inferência. Rollback para runner opt-in, sem substituir checkpoints de agentes. GO só se ganho em retomada/manutenção justificar dependência. Relacionadas #41 #61 #66 #71 #79.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/82

### #83 — Eventos transacionais de conhecimento e invalidação confiável
Avaliar Spring Modulith Event Publication Registry para eventos de geração publicada, revisão revogada e cache invalidado, mantendo PostgreSQL e sem broker obrigatório. Comparar atualização síncrona/transacional simples, outbox local e registry. Não confundir republicação com exactly-once ou substituir journal operacional.

Critérios: Fixtures de falha entre commit e entrega, eventos repetidos/fora de ordem, revogação e consumidor indisponível; aplicar idempotência por ID/geração, versão monotônica e autorização atual, evitar cache stale após revogação mesmo se consumidor atrasar, medir atraso, backlog, custo e recuperação. Não enviar código/segredos em eventos; rollback para caminho síncrono. GO se consistência observável e custo de manutenção melhores. Relacionadas #32 #34 #46 #66 #70 #77.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/83

### #84 — Arquitetura modular verificável com Spring Modulith
A árvore Java atual concentra os componentes no pacote br.com.vinicius.knowledge. Com as novas capacidades, avaliar módulos internos (ingestão, recuperação, evidência, segurança, inferência, qualificação), sem dividir em microserviços. Spring Modulith permite verificar ciclos e acesso às APIs de módulos; comparar ArchUnit e testes Java simples.

Critérios: Propor contratos e dependências antes de refatorar; verificar ciclos, acessos a internos e separação leitura/escrita, segurança e inferência opt-in; testes de módulos e documentação de relações, startup, build, complexidade, regressão; manter APIs existentes e rollback em pequenos commits. GO se reduzir acoplamento demonstrável sem arquitetura excessiva; não impor framework por conveniência. Relacionadas #27 #35 #59 #67.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/84

### #85 — OpenRewrite LST e análise semântica tipada de código Java
Avaliar OpenRewrite Lossless Semantic Trees e type attribution como complemento ou alternativa ao JavaParser/AST de #40/#63. Resolver referências de tipos e métodos sobre classpath fixado, identificar mudanças de APIs, dependências e consumidores; não confundir referências estáticas com chamadas efetivamente observadas.

Critérios: Comparar AST simples e LST em fixtures com overload, genéricos, interfaces, símbolos homônimos, código incompleto e dependências ausentes; registrar resolvidos/desconhecidos, precisão/cobertura, tempo, RAM, impacto nos resultados GraphRAG e procedência SHA/linhas. Começar somente leitura; receitas de transformação apenas como propostas/diffs em sandbox próprio, sem editar repos consumidores automaticamente. Confirmar licença e versões dos artefatos, rollback para AST. GO por benefício incremental. Relacionadas #40 #63 #64 #65 #78.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/85

### #86 — Recuperação temporal e histórico verificável de conhecimento
O schema atual possui commit_sha e criado_em, mas não representa explicitamente geração ativa, validade temporal, conhecimento observado ou revogação. A consulta atual não recebe revisão no contrato REST. Avaliar snapshots imutáveis (#66), histórico por SHA e consultas as-of com PostgreSQL 17 (range types, exclusion constraints, btree_gist quando disponível). Separar tempo de observação do tempo de validade; Git é DAG, não ordenar ancestralidade por timestamp. Não exigir PostgreSQL 19 nem extensão nova obrigatória.

Critérios: Comparar snapshot explícito vs seleção por geração ativa e histórico temporal; fixtures com branches divergentes, cherry-pick, alteração retroativa, revogação, reindexação, lacunas/intervalos sobrepostos e relógio divergente. Nenhuma recuperação de conteúdo revogado, mesmo em consulta histórica. Medir precisão da revisão, p95, storage, retenção e custo de migração. GO se resolver consultas históricas/impacto sem degradar autorização ou baseline. Rollback para snapshot explícito. Dependências #39 #46 #66 #70 #80 #83.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/86
