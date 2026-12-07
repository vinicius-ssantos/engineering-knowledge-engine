## 1. Schema
- [ ] Adicionar script de migração `src/main/resources/db/migration/V2__fts_lang.sql`: `ALTER TABLE fonte_chunk ADD COLUMN IF NOT EXISTS fts_lang TEXT NOT NULL DEFAULT 'simple'`.
- [ ] Criar índice GIN: `CREATE INDEX IF NOT EXISTS fonte_chunk_fts_idx ON fonte_chunk USING GIN (to_tsvector('simple', conteudo))`.

## 2. HybridRetrievalService
- [ ] Injetar `@Value("${ke.fts-lang:simple}")` como campo `ftsLang`.
- [ ] Substituir literal `'portuguese'` em `searchLexical()` por `ftsLang` via bind param no SQL: `to_tsvector(?, conteudo) @@ plainto_tsquery(?, ?)`.
- [ ] Garantir que o índice GIN seja usado (PostgreSQL usa o índice quando a expressão da query casa com a do índice).

## 3. CorpusIngestionRunner / IngestionService
- [ ] Ler campo `ftsLang` opcional do JSON do inventário (default: valor de `ke.fts-lang`).
- [ ] Passar `ftsLang` para `IngestionService.index()` e persistir na coluna `fts_lang`.

## 4. Testes
- [ ] Teste unitário: `searchLexical` com `ftsLang='english'` gera SQL correto.
- [ ] Teste de integração (com KE_DSN): indexar doc em inglês, buscar com `'english'`, verificar recall > busca com `'portuguese'`.

## 5. Documentação
- [ ] Atualizar `KNOWLEDGE.md` e `README.md` com `ke.fts-lang` property.
- [ ] Atualizar `inventario-corpus.json` para incluir `"ftsLang": "english"` nos repos anglófonos.
