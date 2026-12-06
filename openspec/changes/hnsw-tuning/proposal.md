## Why
O índice HNSW atual usa parâmetros default (`m=16, ef_construction=64, ef_search=40` em pgvector). Benchmarks de 2026 mostram que `ef_search=100` aumenta recall de ~94% para ~98% a custo de +0.1ms de latência — uma troca favorável dado que o projeto já qualificou 92% Recall@10 e tem margem para crescer. Para o volume atual (~300 chunks), o impacto é imperceptível; o tuning fica relevante ao crescer para 50K+ chunks.

## What Changes
- Adicionar `ALTER INDEX fonte_chunk_embedding_idx SET (hnsw.ef_search = 100)` ao schema de migração.
- Recriar o índice com `m=16, ef_construction=128` (dobro do default) para melhor recall a alto volume.
- Documentar os parâmetros e o tradeoff em `KNOWLEDGE.md`.
- Adicionar `SET hnsw.ef_search = 100` como comentário recomendado em `application.properties` via JDBC `ConnectionInitSql`.

## Impact
Requer `DROP INDEX` e `CREATE INDEX` (downtime breve ou `CREATE INDEX CONCURRENTLY`). Índice com `ef_construction=128` usa ~20% mais memória de build mas melhora recall. Sem mudança de API ou código Java.
