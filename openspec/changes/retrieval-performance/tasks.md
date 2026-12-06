## 1. N+1 fix em fetchChunks
- [ ] Substituir loop serial por: `SELECT repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo FROM fonte_chunk WHERE repositorio = ? AND caminho = ANY(?) AND modelo_digest = ? ORDER BY caminho, linha_inicio`.
- [ ] Converter `List<String> paths` para array PostgreSQL: `paths.toArray(String[]::new)` como parâmetro.
- [ ] Preservar a ordem RRF no resultado: após a query em batch, re-ordenar `result` pela ordem de `paths`.
- [ ] Teste: verificar que a ordem dos resultados é a mesma do RRF (não alfabética).

## 2. Pool reduction
- [ ] Injetar `@Value("${ke.retrieval.candidate-pool-multiplier:10}")` em `HybridRetrievalService`.
- [ ] Substituir `LIMIT 1000` por `LIMIT ?` com valor `limit * candidatePoolMultiplier`.
- [ ] Garantir mínimo de 20 candidatos mesmo com `limit=1`.

## 3. EmbeddingProbe otimização
- [ ] Mover `OllamaEmbeddingOptions.builder()...build()` para `private static final EmbeddingOptions DEFAULT_OPTIONS`.
- [ ] Verificar que o objeto é thread-safe (é imutável, portanto sim).

## 4. DIGEST single source
- [ ] Remover `static final DIGEST` de `HybridRetrievalService` e `RetrievalService`.
- [ ] Injetar `@Value("${ke.modelo-digest:ac6da0dfba84...}")` nos construtores; passar ao `IngestionService` também.
- [ ] Atualizar `application.properties` com `ke.modelo-digest=ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d`.

## 5. Benchmark
- [ ] Medir p95 antes/depois com 100 queries repetidas ao index local (Ollama + pgvector).
- [ ] Registrar evidência em `benchmark/perf-retrieval-N+1-fix.json`.
