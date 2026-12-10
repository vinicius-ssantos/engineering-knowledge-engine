# KE-M7 — Recuperação estrutural, integridade e escalabilidade

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO.
Complementa [a avaliação consolidada do Spring AI](KE-M7-spring-ai.md), o [épico #26](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/26) e a futura change OpenSpec (#27).

## 1. Objetivo e distinção de capacidades

Ampliar a recuperação híbrida para relações de engenharia, contexto estrutural e evidências verificáveis, sem abandonar PostgreSQL, pgvector, Ollama ou os contratos atuais. Separar:

- Abstrações Spring AI a confirmar na versão fixada: DocumentRetriever, VectorStoreRetriever, Document/ETL, DocumentMetadata.CONTENT_REF, TokenCountBatchingStrategy, opções Ollama e integração Neo4j. DecisionGuardrailAdvisor é candidato da extensão comunitária Spring AI Decision Extensions, não uma API garantida do núcleo.
- Recursos PostgreSQL/pgvector: consultas recursivas, HNSW, IVFFlat, iterative scans, halfvec, filtros e particionamento.
- Implementações candidatas do Knowledge Engine: GraphRAG, extração AST, recuperação contextual e pai-filho, resolução segura de conteúdo, snapshots imutáveis, orçamento e diversidade MMR, admissão de recursos locais. Não são soluções completas de engenharia entregues prontas pelo Spring AI.

Nenhuma capacidade está qualificada pela mera inclusão. As referências são pontos de partida a verificar e fixar na #27.

## 2. Evidências de inspeção estática e hipóteses

A inspeção da main observou:

| Fonte | Observação | Teste necessário |
|---|---|---|
| IngestaoCorpusRunner.java | Obtém commit do inventário e lê Files.readString do workspace; não verifica explicitamente a correspondência no método observado | Inventário A + workspace B/dirty; verificar controles externos e objetos Git |
| ServicoIngestao.java | Calcula embedding antes de INSERT; ON CONFLICT ignora duplicados pela chave existente | Integridade, geração parcial, modelo/digest e contabilização real |
| ServicoRecuperacaoHibrida.java | Recuperação por caminho, primeiro chunk, score final 0.0, filtro de repo/digest; verificar ordenação e revisão | PostgreSQL real, múltiplas revisões, trecho intermediário, ranking estável |
| ChunkadorTexto.java | Limite de 1400 caracteres, possível truncamento de linha longa | Preservação de conteúdo/linhas e AST |
| ContextoApiController.java | Egress de 50.000 bytes de conteúdo, identidade/escopo no corpo | Autenticação externa, spoofing, limites de tokens e egress real |
| IntegracaoOptinService.java | Deduplicação por caminho, consulta direta ao serviço, fallback; identidade/escopo não usados explicitamente nesse método | Verificar fronteira do chamador, caminhos iguais em repos distintos, autorização e procedência |
| SondaEmbedding.java | qwen3-embedding:0.6b, numCtx 2048, truncate false, keepAlive 30s | Digest real, cold/warm, carga, concorrência e limites |
| db/schema.sql | vector(1024), HNSW cosseno, chave única repo/commit/caminho/linhas sem digest | Versão/modelo, isolamento de índice, planos, atomicidade e migração |

Essas observações não provam exploração, corrupção de dados ou regressão de produção. Revalidar cada fonte no SHA exato do ensaio. Não relabelar métricas históricas como medições da nova arquitetura.

## 3. Arquitetura candidata

```mermaid
flowchart TD
  C[Consumidores de IA] --> A[Identidade e escopo autenticados]
  A --> Q[Consulta original e expansão limitada]
  Q --> L[FTS]
  Q --> V[pgvector]
  Q --> G[Grafo de relações opcional]
  L --> F[Junção RRF e reranking]
  V --> F
  G --> F
  F --> R[Resolução autorizada de conteúdo imutável]
  R --> P[Expansão contextual e pai-filho limitada]
  P --> B[Orçamento bytes e tokens e diversidade]
  B --> S[Filtros e egress]
  S --> E[Contexto com procedência]
  I[Ingestão de objetos Git] --> M[Manifesto e geração atômica]
  M --> L
  M --> V
  M --> G
```

A autorização real deve ser aplicada em cada acesso e travessia, não somente no início do grafo. Filtragem de segredos e política de egress devem ocorrer antes de qualquer envio externo, inclusive durante enriquecimento e reranking. Modelos probabilísticos não são autoridades. O fluxo atual permanece como baseline/fallback qualificado; não usar fallback para contornar bloqueios de segurança.

## 4. Avaliações técnicas

### #63 — GraphRAG e grafo de dependências (P0)

Representar nós de repositório/revisão, arquivo, símbolo (classe, método, interface), contrato, teste, ADR, requisito e serviço. Relações candidatas: IMPLEMENTA, REFERENCIA, CHAMA, TESTA, FUNDAMENTA, DEPENDE_DE. Cada nó/aresta inclui identidade do repo, SHA, fonte e localizador; distinguir evidência direta de inferência. Extração AST e referências explícitas antes de inferência por LLM. Resolver símbolos conservadoramente; chamadas dinâmicas e links ambíguos permanecem desconhecidos até comprovação.

Começar com PostgreSQL (tabelas relacionais e CTE recursiva), usando DocumentRetriever personalizado e junção com busca lexical/vetorial. Limitar profundidade, fan-out, ciclos, duração e volume; reautorizar cada nó. Neo4j/Spring Data Neo4j e Neo4j Vector Store são alternativas somente se houver lacuna mensurada, não uma dependência inicial.

Experimento: consultas de impacto (requisito → contrato → implementação → testes); comparar RAG por trecho corrigido e RAG+grafo, precisão das arestas, cobertura dos vínculos, recall por trecho, qualidade de análise de impacto, p95 e tokens. Testar aresta desatualizada, ciclo, repo não autorizado e resolução ambígua.

### #64 — Contextual Retrieval (P0)

Comparar embedding do trecho original, trecho com prefixo determinístico (repo, caminho, pacote, classe, método, contrato e domínio) e enriquecimento local por modelo somente se necessário. Usar Document/ETL e AST como base. Guardar original imutável separado da representação enriquecida, com versão/hash da transformação e origem. Nenhum resumo vira requisito normativo. Medir métodos homônimos, ambiguidade, recall/MRR, custo de ingestão, tokens e regressão.

### #65 — Parent-Child Retrieval (P1)

Indexar filhos pequenos e recuperar método completo, classe/seção ou imports/contratos necessários somente quando úteis. Comparar filho isolado, janela adjacente e expansão estrutural. Representar vínculo pai/filho com SHA e linhas. Limites por consulta, deduplicação e orçamento #72; toda expansão revalida identidade, revisão e autorização. Testar pai ausente, revogado ou de revisão divergente. Medir completude, precisão, tokens e p95.

### #66 — Ingestão imutável e integridade Git SHA (P0)

Risco observado: inventário aponta A e arquivo no workspace pode conter B ou alterações não commitadas. Preferir leitura do blob/objeto Git da revisão exata (ou verificação equivalente comprovada); validar identidade do repo, caminho, commit, hash SHA-256 do conteúdo, modelo/digest e versão de chunker. Manifesto com quantidades esperadas/realizadas, erros e hashes. Publicar uma geração somente após validação completa; falha parcial não altera geração ativa. Permitir rollback e invalidar cache/referências conforme política. Testar workspace dirty, SHA inválido, repo errado, path traversal, symlink, blob ausente e interrupção de ingestão. Não presumir que o problema já aconteceu.

### #67 — VectorStoreRetriever e menor privilégio (P0)

Confirmar a interface da versão Spring AI fixada. Separar porta de consulta e porta de ingestão no Java, com permissões efetivas no PostgreSQL: papel de leitura, escrita delimitada e migração separada. Uma interface somente leitura não constitui fronteira de segurança por si só. Validar escopo autenticado na consulta/integração opt-in, inclusive fallback; deduplicar por repo/revisão/caminho/trecho, não só caminho. Testar mutação por leitor, revogação, acesso cruzado, escrita fora de escopo, caminhos iguais e ausência de identidade.

### #68 e #69 — Otimização pgvector e halfvec (P1)

Schema atual: vector(1024) e HNSW cosseno. Manter busca exata como referência ANN. Comparar HNSW (m, ef_construction, ef_search), iterative scans em consultas filtradas, IVFFlat, índices auxiliares/parciais e particionamento se a escala justificar. Fixar versão e corpus, medir seletividade repo/SHA/digest, EXPLAIN ANALYZE, tempo de build/inserção/manutenção, p95, recall ANN vs exato e recall por tarefa. Não presumir que ANN melhora recall nem que índice é usado.

Halfvec representa elementos em precisão reduzida: para N vetores de dimensão D, elementos float32 ocupam teoricamente 4ND bytes, float16 2ND bytes; isso exclui cabeçalhos, texto, índices e overhead. Comparar tamanhos reais e perda de qualidade. Matryoshka (#54) reduz dimensionalidade de modelos compatíveis, não precisão; experimentar separadamente e combinado. Considerar reranking em precisão original e rollback. Não misturar espaços vetoriais ou substituir banco sem ganho demonstrado.

### #70 — Document Content References (P1)

Confirmar DocumentMetadata.CONTENT_REF e seu contrato. Comparar conteúdo inline atual com embedding + metadados + referência imutável, resolvendo candidatos após seleção. Resolver somente identificadores internos permitidos (objeto Git/artefato/PostgreSQL), validar escopo, SHA, hash e disponibilidade. Não permitir URL ou caminho arbitrário, travessia de diretórios, resolução desautorizada ou versão alterada. Medir latência, armazenamento, disponibilidade e preservação de referências antigas sob retenção/revogação.

### #71 — Lifecycle e admissão de modelos locais (P1)

Baseline SondaEmbedding: Qwen3 Embedding 0.6B, numCtx 2048, truncate false, keepAlive 30s. Comparar políticas de permanência e carregamento de embeddings, Decision Models candidatos e chat local. Medir RAM/VRAM efetivamente disponíveis (host de referência 32 GB RAM, RTX 4060 Ti 8 GB), cold/warm p95, throughput, load/unload, concorrência, rejeições e recuperação. Limitar fila, tempo e concorrência; respeitar seletor econômico/autoridade já existentes. Virtual threads não aumentam VRAM. Sem fallback pago implícito.

### #72 — Context Budget Engine e diversidade (P0)

O teto de 50 KB de conteúdo existente não equivale a tokens. Preservar ambos e contabilizar envelope de egress conforme política. Avaliar tokenizadores/estimadores por consumidor; TokenCountBatchingStrategy é referência de batching, não engine completo de orçamento. Distribuir contexto adaptativamente conforme bug, arquitetura, teste ou implementação. Selecionar relevância e diversidade por MMR ou algoritmo determinístico equivalente, deduplicar e reservar capacidade de saída; preservar procedência e restrições críticas. Se contexto insuficiente, sinalizar insuficiência. Medir erro estimado/real quando observável, tokens, qualidade e latência; comparar ranking puro, diversidade e alocação adaptativa.

### #73 — Decision Guardrails (P1)

Confirmar disponibilidade, versão, licença e semântica de DecisionGuardrailAdvisor na extensão comunitária Spring AI Decision Extensions (ver também #75 e [controle operacional](KE-M7-controle-operacional.md)). Avaliar entradas/saídas com corpus benigno e adversarial, separadamente de DecisionDocumentFilter (#38). Medir falso positivo/negativo, latência, custo, comportamento sob timeout e erro. Aplicar fail-closed onde exigido pela política; sanitizar logs e não enviar segredos ao avaliador. Guardrail probabilístico não concede autorização, não substitui sandbox ou controle de egress; avaliar defesa em profundidade, não alegar segurança perfeita.

## 5. Sequência e protocolo

1. Formalizar #27 e congelar baseline original #29; #46 e #61 fornecem fronteiras e fixtures. Priorizar #66/#67/#39 para integridade, autorização e recuperação correta.
2. #40 fornece extração AST. Comparar #64/#65/#63 separadamente e combinados sobre baseline corrigida; #72 limita expansão de contexto. Nenhum banco novo sem lacuna comprovada.
3. #68/#69 usam busca exata e corpus/índice versionados; #70 depende de #66/#67. #71 complementa economia e inferência local. #73 complementa segurança, não substitui #46.
4. Comparar baseline original, baseline corrigida e ablações de cada capacidade. Fixar revisão/corpus/modelo/configuração e holdout; declarar p95 e tolerância de qualidade antes de medir. Métricas: Recall@10 por arquivo e trecho, MRR/nDCG, precisão de relações, relevância, tokens/chamadas, RAM/VRAM, armazenamento real, ingestão, p95 e testes negativos.
5. #36 consolida #27–#61 e #63–#73 (46 issues técnicas desta etapa incluindo a própria #36; #62 é PR. O escopo ampliado para 52 consta no inventário consolidado e no documento de controle operacional). GO/NO-GO/ADIAR fundamentado por capacidade. Ausência de medição não é PASS; zero vazamentos e operações indevidas nas fixtures qualificadas. Sem gates humanos obrigatórios, mantendo gates técnicos.

## 6. Referências de partida

- https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
- https://docs.spring.io/spring-ai/reference/api/vectordbs.html
- https://docs.spring.io/spring-ai/reference/api/vectordbs/pgvector.html
- https://docs.spring.io/spring-ai/reference/api/vectordbs/neo4j.html
- https://docs.spring.io/spring-ai/reference/api/embeddings/ollama-embeddings.html
- https://github.com/pgvector/pgvector
- https://github.com/spring-projects/spring-ai
- src/main/java/br/com/vinicius/knowledge/ e src/main/resources/db/schema.sql.

Não foram executados benchmarks, reproduções de falhas ou protótipos nesta documentação. Nenhuma alteração funcional, migração produtiva ou autorização adicional foi realizada.
