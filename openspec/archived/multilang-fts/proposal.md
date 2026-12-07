## Why
O `HybridRetrievalService.searchLexical()` usa `to_tsvector('portuguese', ...)` e `plainto_tsquery('portuguese', ...)` hardcoded. Os 30 repositórios indexados incluem repos em inglês (central-mcp-gateway, mcp-dev-workspace, etc.) cujos KNOWLEDGE.md estão em português, mas cujos ADRs e specs são em inglês. FTS com dicionário errado perde stemming: "authentication" não casa com "authenticate", "configured" não casa com "configure". Com o dicionário correto, o componente lexical da fusão RRF melhora significativamente.

## What Changes
- Adicionar coluna `fts_lang TEXT NOT NULL DEFAULT 'portuguese'` à tabela `fonte_chunk` (migration Flyway ou script DDL).
- Expor `ke.fts-lang` como propriedade global (default: `'simple'` — sem stemming, funciona para qualquer língua) e, futuramente, por repositório via `inventario-corpus.json`.
- Parametrizar `searchLexical()` para usar a coluna `fts_lang` ou propriedade global em vez do literal `'portuguese'`.
- Adicionar campo `ftsLang` opcional em cada entrada do `inventario-corpus.json`; default `'simple'`.
- Criar índice GIN de FTS no schema: `CREATE INDEX fonte_chunk_fts_idx ON fonte_chunk USING GIN (to_tsvector('simple', conteudo))` para acelerar buscas sem depender de um único dicionário.
- Testar com consulta em inglês ("authentication flow") em repo indexado como `'simple'` vs `'portuguese'`.

## Impact
Requer migração de schema (nova coluna + índice). Sem mudança na API pública. Re-ingestão não é obrigatória (default 'simple' funciona para corpus misto). Melhora recall lexical especialmente para repos anglófonos.
