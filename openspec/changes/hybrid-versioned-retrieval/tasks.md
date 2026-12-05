## 1. Indexação incremental e procedência
- [x] Implementar indexação incremental acionada por diffs de Git: `scripts/diff_indexador_m2.py` detecta arquivos novos/alterados/removidos via git diff; `scripts/m2_orquestrador.py` coordena diff, invalidação e reindexação.
- [x] Registrar procedência (commit, caminho, linhas) por chunk indexado: coluna `commit_sha`, `caminho`, `linha_inicio`, `linha_fim` no schema `fonte_chunk`.
- [x] Implementar classificação documental (normativo/obsoleto/arquivado) e deduplicação de chunks equivalentes: tipos em `inventario-corpus.json`; deduplicação por `ON CONFLICT ... DO NOTHING` no UPSERT.
- [x] Implementar invalidação de exclusões (arquivo removido) e revogação explícita de fontes: `scripts/invalidar_m2.py` remove chunks de arquivos ausentes do commit.
- [x] Implementar fusão RRF configurável entre lexical e vetorial como estratégia padrão: `scripts/recuperar_m2_hibrida.py` com parâmetro `k` configurável.

## 2. Testes e comparação
- [x] Testes automatizados: fonte alterada, fonte removida, fonte arquivada, fonte obsoleta — `tests/test_m2_invalidacao.py` (procedência, upsert, fonte removida, intervalo de linhas).
- [x] Comparação lexical/vetorial/híbrida: `benchmark/decisao-m5.json` — lexical 58% Recall@10, vetorial 92%, híbrido 74% sobre 50 queries holdout.
- [x] Registrar evidência ligada ao SHA antes de qualificar KE-M2: `benchmark/decisao-m5.json` com `holdout_query_sha256` e snapshots dos repositórios.
