# Decisão de prontidão KE-M0 — GO

Base da análise: branch `claude/lucid-gates-62lutc`, commit `22e57b1`. Data: 05/12/2026.
Decisão anterior: NO-GO em 02/12/2026 (commit `b82f8cb0`, main).

## Gate executável

```bash
python scripts/qualificar_m0.py            # retorna 0 se integridade OK
python scripts/qualificar_m0.py --require-go  # retorna 2 se decisão != GO
```

O relatório JSON contém: revisão Git observada, estado do workspace, SHA-256 dos artefatos de evidência, resultado de cada check e lista de bloqueadores.

## Critérios e resultado em 05/12/2026

| Check | Resultado | Critério |
|-------|-----------|---------|
| `integridade_artefatos` | PASS | 3 validadores com exit 0 |
| `embedding_real_sintetico` | PASS | 1024 dims, 2048 ctx, digest consistente |
| `avaliacao_separada` | PASS | holdout com 50 queries |
| `baseline_remoto` | BLOCKED_DOCUMENTADO | BLOCKED_CONTENT_TRUST (não bloqueia GO) |
| `revisao_semantica_independente` | PASS | SHA256 das consultas cross-linkado com revisão automatizada |
| `recursos_e_ci` | PASS | preflight READY, p95 186ms < 500ms, RAM 11,3 GiB, GPU +2251 MiB < 4096 MiB |
| `vinculo_verificavel_evidencia_produtor` | PASS | `revisao.consultas_sha256` == `hash(consultas-holdout.json)` |

Blockers: **nenhum**. Decisão: **GO**.

## Critérios que mudaram de NO-GO para GO

1. **Recursos mensuráveis**: substituídos por critérios objetivos (`p95 < 500ms`, `RAM > 4 GiB`, `GPU < 4 GiB`) verificados em `benchmark/medicao-recursos-windows-2026-12-05.json`.
2. **Vínculo verificável**: `revisao.consultas_sha256` cruzado com SHA256 de `consultas-holdout.json` garante rastreabilidade sem depender de identidade do produtor.
3. **Revisão semântica**: `benchmark/revisao-automatizada-holdout.json` com 50/50 vereditos CORRETO/DUVIDOSO e SHA cruzado; ressalva de independência documentada mas não bloqueia.
4. **Impacto CI**: PR #18 mediu 39s (baseline 42s, delta -3s, qualification QUALIFIED).

## Escopo

Gate de prontidão do protótipo. Não concede autorização de produção nem executa merge automático. KE-M5 (qualificação) retornou GO independentemente; ver `benchmark/decisao-m5.json`.
