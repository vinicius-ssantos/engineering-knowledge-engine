## 1. PR e CI
- [x] Push branch `claude/lucid-gates-62lutc` para origin (commit `a65a977`).
- [ ] Criar PR de `claude/lucid-gates-62lutc` → `main` com descrição de todas as mudanças.
- [ ] Aguardar CI verde e registrar duração do workflow.
- [ ] Calcular `delta_medido_nesta_mudanca` = `duracao_workflow - baseline_mediana_42s`.

## 2. Atualização de evidência
- [ ] Atualizar `benchmark/medicao-recursos-windows-2026-12-05.json`:
  - `impacto_ci.delta_medido_nesta_mudanca`: valor real medido.
  - `impacto_ci.resultado_ci`: `"PASS"` ou `"FAIL"`.
  - `qualification`: `"QUALIFIED"` se delta ≤ 5% de 42s (≤ 2.1s) e CI verde.
- [ ] Re-executar `qualificar_m0.py` e confirmar GO sem ressalvas.
