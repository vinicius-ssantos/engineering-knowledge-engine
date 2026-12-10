## ADDED Requirements

### Requirement: KE-31 RAG adaptativo e especialistas de conhecimento
O Knowledge Engine SHALL satisfazer o escopo de #31 nesta change: Prototipar classificação por intenção, filtros por tipo de fonte, recuperação híbrida existente, avaliação de suficiência, reformulação limitada e especialistas de código/arquitetura/OpenSpec. Comparar Java convencional e framework, sem criar serviços independentes.

#### Scenario: Qualificação de KE-31
- **WHEN** o escopo de #31 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: No máximo duas recuperações adicionais configuráveis e teto de contexto existente; preservar procedência e isolamento por repo; fallback para RAG padrão; avaliar Recall@10, relevância e p95, inclusive consultas ambíguas e evidência insuficiente.

### Requirement: KE-38 Document Reranking e filtragem inteligente
O Knowledge Engine SHALL satisfazer o escopo de #38 nesta change: Avaliar DecisionDocumentReranker e DecisionDocumentFilter (confirmar APIs); comparar RRF atual, ranking corrigido e reranking local, com filtragem de irrelevância, contradição e prompt injection.

#### Scenario: Qualificação de KE-38
- **WHEN** o escopo de #38 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Recall@10, MRR, nDCG, precisão por trecho, tokens e latência em corpus fixado; teste adversarial, falha segura e fallback delimitado; filtro probabilístico não substitui autorização. Depende da correção de ranking KE-M7-13; relacionadas #29 #31 #36.

### Requirement: KE-40 Chunking semântico baseado em AST Java
O Knowledge Engine SHALL satisfazer o escopo de #40 nesta change: Comparar ChunkadorTexto (1400 caracteres, truncamento de linha longa), TokenTextSplitter e AST via JavaParser ou alternativa qualificada; manter estratégia para Markdown e outras linguagens.

#### Scenario: Qualificação de KE-40
- **WHEN** o escopo de #40 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Preservar conteúdo e posições originais, método/classe/pacote, fallback para sintaxe inválida, linhas longas sem perda silenciosa, limites de tokens; benchmark por trecho, custo de ingestão e regressão. Relacionadas #29 #31.

### Requirement: KE-41 Pre-computed Embeddings e indexação em lotes
O Knowledge Engine SHALL satisfazer o escopo de #41 nesta change: Avaliar API de vetores pré-calculados do Spring AI 2.1, batching, cache por hash e versão/dimensão/digest do modelo, reindexação incremental e armazenamento JDBC versus VectorStore sem perder metadados.

#### Scenario: Qualificação de KE-41
- **WHEN** o escopo de #41 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes de atualização e invalidação, falha parcial, deduplicação com procedência e isolamento, alteração de modelo/dimensão, medição de chamadas, tempo e RAM; sem migração obrigatória de banco. Relacionadas #32 #33.

### Requirement: KE-53 Multi-Query e Query Transformers
O Knowledge Engine SHALL satisfazer o escopo de #53 nesta change: Avaliar RewriteQueryTransformer, CompressionQueryTransformer, TranslationQueryTransformer, MultiQueryExpander, DocumentJoiner e RetrievalAugmentationAdvisor conforme APIs reais. Incluir consultas PT-BR/EN e símbolos de código.

#### Scenario: Qualificação de KE-53
- **WHEN** o escopo de #53 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar consulta única com expansão limitada, preservar consulta original e identidade/escopo/SHA em cada busca, deduplicar por procedência; medir recall por trecho, MRR, p95, tokens e chamadas; teto explícito de fan-out, timeout e fallback. Relacionadas #31 #38 #39 #40.

### Requirement: KE-64 Contextual Retrieval e enriquecimento estrutural
O Knowledge Engine SHALL satisfazer o escopo de #64 nesta change: Avaliar metadados de pacote, classe, método, contrato, caminho e domínio no texto destinado a embeddings, usando Document/ETL Spring AI e AST. Comparar texto original, enriquecimento determinístico e, se necessário, resumo local candidato.

#### Scenario: Qualificação de KE-64
- **WHEN** o escopo de #64 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Separar conteúdo original imutável do texto enriquecido com versão/hash do transformador; preservar linhas e procedência; medir recall por trecho, MRR, precisão em métodos homônimos, custo de ingestão e contexto. Não tornar resumos gerados fonte normativa. Relacionadas #38 #40 #41 #53.

### Requirement: KE-65 Parent-Child Retrieval para código e documentação
O Knowledge Engine SHALL satisfazer o escopo de #65 nesta change: Indexar filhos pequenos (métodos/trechos) e recuperar pais autorizados (classe, seção, imports/contratos relevantes) sob orçamento, como extensão própria do Modular RAG. Comparar recuperação de filho isolado, janela adjacente e expansão estrutural.

#### Scenario: Qualificação de KE-65
- **WHEN** o escopo de #65 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures com método no meio da classe, documentos longos, pai ausente ou revogado; expansão limitada, deduplicação e validação do SHA/escopo de todos os trechos; medir relevância, completude, tokens e p95. Relacionadas #31 #39 #40 #53 e KE-M7-37/45.

### Requirement: KE-68 Otimização HNSW, IVFFlat e pgvector
O Knowledge Engine SHALL satisfazer o escopo de #68 nesta change: Partir de schema atual vector(1024), índice HNSW cosseno. Comparar busca exata, HNSW (m/ef_construction/ef_search), iterative scans, IVFFlat, índices auxiliares/parciais e particionamento apenas se justificado, com filtros repo/SHA/digest.

#### Scenario: Qualificação de KE-68
- **WHEN** o escopo de #68 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: EXPLAIN ANALYZE em fixtures/corpus representativo e versões fixadas; medir recall ANN contra exato, recall de tarefa, p95, espaço, tempo de build, inserção e manutenção, seletividade e planos. Evitar tuning em holdout, migração ou troca de banco sem evidência. Relacionadas #29 #39 #41 #54 #61.

### Requirement: KE-69 Halfvec e quantização vetorial
O Knowledge Engine SHALL satisfazer o escopo de #69 nesta change: Avaliar halfvec float16 e, se pertinente, quantização de candidatos e reranking em precisão original; distinguir redução de precisão de Matryoshka (dimensão). Manter índice original e comparar combinações isoladamente.

#### Scenario: Qualificação de KE-69
- **WHEN** o escopo de #69 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Medir tamanho real (heap/índice), latência, recall ANN e de tarefa, MRR/nDCG, erro de distância e impacto da conversão/reindexação. Rejeitar perda além de limiar predefinido; rollback sem misturar espaços/modelos. Relacionadas #41 #54 e KE-M7-41.

### Requirement: KE-70 Document Content References e resolução de conteúdo
O Knowledge Engine SHALL satisfazer o escopo de #70 nesta change: Confirmar suporte de DocumentMetadata.CONTENT_REF; avaliar índice com referência imutável a objetos Git/artefatos ou conteúdo PostgreSQL, resolvido somente após seleção de candidatos. Contrastar com armazenamento inline atual.

#### Scenario: Qualificação de KE-70
- **WHEN** o escopo de #70 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Resolver apenas identificadores permitidos, validar identidade, escopo, SHA/hash e versão; rejeitar path traversal, URLs arbitrárias, referências ausentes/revogadas e conteúdo alterado; medir latência, storage, disponibilidade e consistência de versões antigas. Relacionadas #32 #46 #60 e KE-M7-39.

### Requirement: KE-72 Context Budget Engine e diversidade MMR
O Knowledge Engine SHALL satisfazer o escopo de #72 nesta change: Complementar limite existente de egress em bytes com orçamento de tokens dependente do modelo consumidor; estudar estimadores/tokenizadores, TokenCountBatchingStrategy como referência e seleção por relevância/diversidade (MMR), distribuição adaptativa por tipo de tarefa e reserva de saída.

#### Scenario: Qualificação de KE-72
- **WHEN** o escopo de #72 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Medir erro estimado vs real quando disponível, tokens totais e qualidade; casos de código PT-BR/EN, chunks duplicados, contexto insuficiente e truncamento; respeitar simultaneamente limite de bytes, escopo, procedência, reserva e orçamento, sem omitir restrições normativas críticas. Relacionadas #29 #31 #33 #38 #44 #53 #55.

### Requirement: KE-78 Grounded Responses e contratos de evidência
O Knowledge Engine SHALL satisfazer o escopo de #78 nesta change: Avaliar Modular RAG e comportamento com contexto vazio; propor contrato estruturado de resposta com status de evidência, afirmações, referências repo/SHA/caminho/linhas/hash, lacunas e necessidade de recuperação adicional. Distinguir hipótese de fato, evidência normativa de dado não confiável.

#### Scenario: Qualificação de KE-78
- **WHEN** o escopo de #78 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures com ausência, contradição, citações inexistentes, SHA incorreto, conteúdo não autorizado e prompt injection; validação determinística de referências e contrato, avaliação independente de suporte semântico; medir precisão/cobertura de citações e abstention, qualidade/tokens. Sem confiança numérica inventada nem alegação factual sem base. Relacionadas #31 #38 #45 #46 #63 #66 #70 #72.

### Requirement: KE-88 Recuperação lexical especializada em código — FTS e Apache Lucene
O Knowledge Engine SHALL satisfazer o escopo de #88 nesta change: ServicoRecuperacaoHibrida.java utiliza to_tsvector('portuguese', conteudo) e plainto_tsquery, sem ordenação explícita, inclusive para código. #39 corrige recuperação por trecho; esta avaliação compara representação e ranking lexical especializado, não duplica correção.

#### Scenario: Qualificação de KE-88
- **WHEN** o escopo de #88 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Corpus com símbolos exatos, overload, FQCN, caminhos, stack traces, português/inglês, pontuação e siglas; medir Recall@10 por trecho, MRR/nDCG, p95, RAM/disco, indexação, atualização e desempenho downstream #87. Preservar identidade repo/SHA/geração, autorizar antes da pesquisa e revalidar candidatos; testar remoção/revogação, índices fora de sincronia, query inválida/complexa, limites de expansão e fallback. Fixar holdout e limiares antes de medir; GO somente por ganho incremental versus FTS mais simples sem regressão de segurança ou custo injustificado. Rollback desligar índice opcional; PostgreSQL continua autoridade. Sem inferência paga ou produção.

### Requirement: KE-89 Late Interaction e recuperação sparse/multivetorial especializada
O Knowledge Engine SHALL satisfazer o escopo de #89 nesta change: EmbeddingModel Spring AI retorna vetor float[] por entrada e o schema atual vector(1024) armazena um vetor por chunk. Avaliar representações por token e sparse aprendidas, não confundir com Matryoshka (#54), halfvec (#69) ou reranker cross-encoder (#38).

#### Scenario: Qualificação de KE-89
- **WHEN** o escopo de #89 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar top-K 10/20/50 como candidatos pré-registrados, recall/nDCG/MRR por trecho e produtividade #87, p95, tempo de ingestão, armazenamento, RAM/VRAM, custo e throughput. Testar idiomas PT-BR/EN, nomes de código, truncamento, tokens vazios, vetores incompatíveis, cache/revogação e isolamento. MaxSim soma similaridades máximas por token de consulta; implementar fixture determinística contra cálculo de referência; avaliar máscara e normalização. Evitar índice multivetorial integral até reranking limitado justificar valor. GO somente com ganho medido no holdout e recursos admitidos; rollback para denso/FTS, sem misturar espaços. Sem serviços externos pagos ou novas dependências produtivas obrigatórias.

### Requirement: KE-90 Learning to Rank e ranking de engenharia baseado em feedback
O Knowledge Engine SHALL satisfazer o escopo de #90 nesta change: RRF combina rankings sem aprender pesos de sinais. Avaliar ranking aprendido sobre candidatos autorizados para tarefas de engenharia, distinguindo de reranking neural #38/#89 e busca lexical #88. Usar somente feedback explícito de relevância e resultados verificados de tarefas; clique, posição e seleção pelo agente não são automaticamente rótulos de relevância.

#### Scenario: Qualificação de KE-90
- **WHEN** o escopo de #90 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Separação treino/dev/holdout por tarefa, grupo de consultas, repo/revisão e tempo; evitar duplicatas bilíngues entre splits e vazamento de solução. Comparar nDCG@10, MRR, recall por trecho, p95, RAM/CPU e produtividade #87; testar cold start, sinais ausentes, distribuição deslocada, feedback malicioso, modelo incompatível e acesso negado. Registrar custo de rotulação/treino e variabilidade, pré-fixar limiares. Sem atualização automática do modelo produtivo; rollback RRF/score linear. GO apenas por ganho incremental sobre alternativa simples e segurança preservada; ADIAR se faltarem rótulos independentes. Sem inferência paga, rollout ou ampliação de autorização.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
