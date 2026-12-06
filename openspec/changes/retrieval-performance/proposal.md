## Why
O `HybridRetrievalService.fetchChunks()` executa uma query SQL por caminho retornado pelo RRF (até 20 queries seriais). Com latência de 1-2ms por query e 20 resultados, isso adiciona 20-40ms ao p95. Pior: com pools de candidatos de 1000 (LIMIT 1000 em searchLexical e searchVector), o RRF processa até 1000 caminhos mas o fetch só é executado para os top-N — o pool pode ser reduzido para `limit × 10` sem impacto no recall para queries típicas.

Adicionalmente, `EmbeddingProbe` reconstrói `OllamaEmbeddingOptions` em cada chamada a `generate()`, criando objeto imutável desnecessariamente por requisição.

## What Changes
- **N+1 fix**: substituir loop de queries em `fetchChunks()` por uma única query `WHERE caminho = ANY(?) AND repositorio = ?` com array PostgreSQL.
- **Pool reduction**: reduzir `LIMIT 1000` para `limit * 10` (configurável via `ke.retrieval.candidate-pool-multiplier=10`) em ambos `searchLexical` e `searchVector`.
- **EmbeddingProbe**: mover `OllamaEmbeddingOptions.builder()...build()` para campo estático final.
- **DIGEST single source**: remover `static final DIGEST` de `HybridRetrievalService` e `RetrievalService`; injetar via `@Value("${ke.modelo-digest}")` como único ponto de configuração.

## Impact
Redução de 20 queries seriais para 1 por requisição = redução esperada de 15-35ms no p95. Pool reduction de 1000→200 reduz memória e processamento RRF em 5×. Sem mudança no contrato da API.
