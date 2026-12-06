## 1. Schema migration
- [ ] Criar `V3__hnsw_tuning.sql` (ou incluir na V1 se Flyway ainda não aplicado):
  ```sql
  DROP INDEX IF EXISTS fonte_chunk_embedding_idx;
  CREATE INDEX fonte_chunk_embedding_idx
    ON fonte_chunk USING hnsw (embedding vector_cosine_ops)
    WITH (m = 16, ef_construction = 128);
  ```
- [ ] Adicionar configuração de sessão em `PgVectorConfig.dataSource()`: após criar o datasource, executar `SET hnsw.ef_search = 100` via `JdbcTemplate` ou `ConnectionInitSql`.

## 2. Benchmark
- [ ] Medir Recall@10 antes/depois com 100 queries do `consultas-holdout.json`.
- [ ] Registrar resultado em `benchmark/hnsw-tuning-evidence.json` com campos: `ef_search`, `recall_at_10`, `p95_ms`.

## 3. Documentação
- [ ] Atualizar `KNOWLEDGE.md` Gotchas com: "HNSW: m=16, ef_construction=128, ef_search=100; ajustar ef_search por sessão se necessário".
- [ ] Atualizar `schema.sql` e migration com os novos parâmetros.
