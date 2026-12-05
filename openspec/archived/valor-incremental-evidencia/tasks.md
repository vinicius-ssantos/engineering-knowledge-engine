## 1. Script de avaliação
- [x] Implementar `scripts/avaliar_valor_incremental.py`:
  - Carrega dados de `resultado-holdout.json` (ranks por-query já disponíveis).
  - Para cada query: classifica lexical/vetorial hit (rank ≤ 10) ou miss.
  - Calcula `hits_vetorial_only`, `hits_lexical_only`, `hits_ambos`, `hits_nenhum`.
  - Calcula `valor_incremental_pct_sobre_lexical` e `recuperacao_de_misses_lexical_pct`.

## 2. Evidência
- [x] Executar script contra `resultado-holdout.json` e gerar `benchmark/valor-incremental.json`.
  - 50 queries holdout; lexical 29 hits, vetorial 46 hits, 19 vetorial_only (65.5% a mais), 90.5% misses recuperados.

## 3. Testes
- [x] `tests/test_valor_incremental.py`: 15 testes (ClassificarQueryTest×3, AvaliarValorIncrementalTest×8, HoldoutRealTest×4).
- [x] HoldoutRealTest usa `resultado-holdout.json` real e valida que vetorial supera lexical.
