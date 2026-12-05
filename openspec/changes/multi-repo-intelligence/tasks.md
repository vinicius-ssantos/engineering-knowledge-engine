## 1. Pré-condição
- [x] Confirmar decisão GO registrada e verificável de KE-M5: `benchmark/decisao-m5.json` → `"decisao": "GO"`, `"estrategia_recomendada": "vetorial"`, `holdout_query_sha256` verificável.

## 2. Escopo e modelo de ameaças
- [x] Definir escopo específico (código, issues, PRs, relações estruturais) e exclusões explícitas: `scripts/avaliar_m6_escopo.py` define `conteudos_candidatos` (código, issues, pull_requests) com exclusões (artefatos compilados, binários, fixtures com segredos).
- [x] Produzir modelo de ameaças específico para os novos tipos de conteúdo: `benchmark/decisao-m6.json` lista ameaças por tipo de conteúdo (prompt_injection_via_comentarios, segredos_em_codigo_fonte, conteudo_nao_revisado_de_terceiros, etc.) e mitigações via KE-M3.
- [x] Produzir evidência de valor incremental mensurável: `benchmark/valor-incremental.json` — 19/50 queries recuperadas **só** pelo vetorial (+65.5% vs lexical); 90.5% dos misses lexicais recuperados.
- [x] Avaliar atualidade (staleness) e custo de recursos: `benchmark/decisao-m6.json` inclui `custo_estimado` (RAM incremental dentro de 4 GiB para 4 repos) e 6 condições de adoção para controle de staleness.
- [x] Registrar decisão de adoção condicional ligada ao SHA: `benchmark/decisao-m6.json` → `"recomendacao": "CONDICIONAL"`, ligado ao SHA de M5 (prereq_m5 verificado), sem adoção automática.
