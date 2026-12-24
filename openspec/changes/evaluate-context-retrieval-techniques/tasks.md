# Tasks — Pesquisa: qualidade do contexto e ranking

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #31 — RAG adaptativo e especialistas de conhecimento: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #31 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #38 — Document Reranking e filtragem inteligente: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #38 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #40 — Chunking semântico baseado em AST Java: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #40 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #41 — Pre-computed Embeddings e indexação em lotes: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #41 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #53 — Multi-Query e Query Transformers: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #53 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #64 — Contextual Retrieval e enriquecimento estrutural: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #64 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #65 — Parent-Child Retrieval para código e documentação: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #65 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #68 — Otimização HNSW, IVFFlat e pgvector: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #68 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #69 — Halfvec e quantização vetorial: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #69 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #70 — Document Content References e resolução de conteúdo: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #70 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #72 — Context Budget Engine e diversidade MMR: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #72 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #78 — Grounded Responses e contratos de evidência: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #78 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #88 — Recuperação lexical especializada em código — FTS e Apache Lucene: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #88 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #89 — Late Interaction e recuperação sparse/multivetorial especializada: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #89 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #90 — Learning to Rank e ranking de engenharia baseado em feedback: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #90 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #31: SAI-06, SAI-07, SAI-08, KE-E04. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #38: SAI-09, SAI-19, KE-E05. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #40: SAI-03, KE-E02. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #41: SAI-02, SAI-04, SAI-18, KE-E03, KE-E08, K-Q05. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #53: SAI-07, SAI-08, KE-E04. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #64: SAI-08, KE-E03. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #65: KE-E02, KE-E03. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #68: SAI-04, KE-E09, K-Q07. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #69: SAI-04, SAI-18, KE-E09. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #70: SAI-07. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #72: SAI-10, KE-E07, K-Q12. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #78: SAI-10, SAI-19, K-Q16. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #88: KE-E01, K-Q08. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #89: KE-E09. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #90: SAI-09, KE-E05. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
