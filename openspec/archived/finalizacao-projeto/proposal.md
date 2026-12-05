## Why
O projeto concluiu KE-M0 → KE-M6 com decisão GO (vetorial 92% Recall@10) e KE-M6 CONDICIONAL, mas três lacunas impedem chamar o projeto de "plenamente funcional": (1) todo o trabalho (31 commits) está num branch de feature não mergeado em `main`; (2) `docs/DECISAO-KE-M0.md` ainda declara "NO-GO" da análise de 02/12/2026, embora o gate retorne GO desde 05/12/2026; (3) não existe README.md no projeto.

## What Changes
- `README.md`: entrada do projeto — o que é, pré-requisitos, como executar, estado atual.
- `docs/DECISAO-KE-M0.md`: atualização refletindo a decisão GO de 05/12/2026 e os critérios que passaram a ser mensuráveis.
- Merge do PR #18 (`claude/lucid-gates-62lutc` → `main`) para que todo o trabalho fique na branch principal.

## Impact
Sem mudança de comportamento de runtime. Escopo: documentação e consolidação de branch. Requer CI verde no HEAD do branch (já verificado: 39s, `success`).
