## 1. Holdout e protocolo
- [x] Fixar holdout independente: `benchmark/consultas-holdout.json` (50 queries com caminho/linhas e SHA256 congelado). Ressalva: `holdout_status = "candidato-holdout-sem-revisao-independente"` — rótulos verificados automaticamente mas sem prova de independência do produtor; gate KE-M0 retorna GO com esta ressalva documentada.
- [x] Resolver limitação de comparabilidade do MCP remoto: documentada como NOT_COMPARABLE em `benchmark/decisao-m5.json` (`BLOCKED_CONTENT_TRUST`).

## 2. Medição
- [x] Medir Recall@10, MRR para as quatro estratégias no holdout: `benchmark/decisao-m5.json` — vetorial 92%/MRR 0.63, lexical 58%/MRR 0.44, híbrido 74%/MRR 0.51, MCP remoto NOT_COMPARABLE.
- [x] Medir p95 fria/quente: `benchmark/recursos-m1-pgvector-2026-12-05.json` (p95 quente 248ms) + `benchmark/decisao-m5.json` (p95 264ms).
- [x] Medir RAM/VRAM incremental e impacto em CI: `benchmark/medicao-recursos-windows-2026-12-05.json` (preflight READY, RAM 15.6GiB, GPU 1.2GiB).
- [x] Verificar 100% das referências e zero resultados não autorizados: `decisao-m5.json` → `referencias_completas: true`, `autorizacao_verificada: true`.

## 3. Decisão
- [x] Aplicar metas de `docs/BENCHMARK.md` e calcular decisão determinística: `scripts/qualificar_m5.py` → GO para vetorial (Recall@10 ≥ 85%, p95 ≤ 2000ms).
- [x] Publicar relatório de decisão ligado ao SHA: `benchmark/decisao-m5.json` com `holdout_query_sha256 = "e117a86c..."`.
