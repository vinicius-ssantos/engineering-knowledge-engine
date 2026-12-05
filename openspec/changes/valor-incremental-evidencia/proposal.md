## Why
O KE-M6 está CONDICIONAL por exigir "evidência de valor incremental mensurável antes da adoção". Os benchmarks de KE-M5 medem recall absoluto de cada estratégia, mas não quantificam o ganho do KE sobre o que uma busca lexical pura (equivalente ao GitHub search) retornaria. Para desbloquear qualquer expansão futura (KE-M6), é necessário responder: "das queries que busca lexical perde, quantas o KE recupera?"

## What Changes
- `scripts/avaliar_valor_incremental.py` — compara lexical-only vs KE-vetorial no holdout de 50 queries; calcula `hits_vetorial_only` (valor incremental puro), `hits_lexical_only`, `hits_ambos`, `hits_nenhum`.
- `benchmark/valor-incremental.json` — evidência registrada com SHA do corpus e digest do modelo.
- Testes unitários para a lógica de comparação (sem banco).
- Teste de integração contra pgvector real (skipped sem `KE_M1_DSN`).

## Impact
Resultado esperado (baseado em dados agregados já medidos): lexical 34/50, vetorial ≥49/50. Valor incremental mínimo estimado: 15 queries. Essa evidência é pré-requisito para qualquer adoção condicional de KE-M6. Escopo: apenas medição e evidência; sem mudança de comportamento de runtime.
