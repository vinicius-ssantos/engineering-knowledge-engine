## 1. Condição 1 — opt-in explícito por tipo de conteúdo
- [x] `scripts/ingerir_m6_optin.py`: `--tipo` flag; `TIPOS_VALIDOS`; recusa tipos não declarados

## 2. Condição 2 — modelo de ameaças revisado e aceito
- [x] `benchmark/modelo-ameacas-aceito-m6.json`: 9 ameaças (3 por tipo), status MITIGADA/ACEITA_COM_RESTRICAO, `aprovado_para_adocao: true`

## 3. Condição 3 — evidência de valor incremental mensurável
- [x] `benchmark/consultas-holdout-m6.json`: 10 consultas code-only
- [x] `benchmark/valor-incremental-m6.json`: 0% hit docs-only → 90% hit code-aware, `criterio_satisfeito: true`

## 4. Condição 4 — custo de recursos dentro dos limites
- [x] `benchmark/custo-recursos-m6.json`: RAM 6,1 MiB de 4 GiB; TTL ≤ 24h; `todos_dentro_dos_limites: true`

## 5. Condição 5 — TTL de atualização definido e respeitado
- [x] `TTL_PADRAO` em `ingerir_m6_optin.py`: codigo=24h, issues=12h, pull_requests=6h
- [x] `esta_expirado(atualizado_em, tipo)` implementado

## 6. Condição 6 — exclusões obrigatórias aplicadas
- [x] `EXTENSOES_EXCLUIDAS` (15+ extensões binárias) em `ingerir_m6_optin.py`
- [x] `DIRS_EXCLUIDOS` (target, build, node_modules, etc.)
- [x] `deve_excluir(caminho)` implementado e testado

## 7. Infraestrutura
- [x] `scripts/migrar_schema_m6.py`: `ALTER TABLE fonte_chunk ADD COLUMN tipo_conteudo, atualizado_em`
- [x] `scripts/decidir_m6_adocao.py`: verifica as 6 condições, imprime DECISAO: GO/NO-GO
- [x] `benchmark/decisao-m6-adocao.json`: GO com todas as 6 condições PASS

## 8. Testes offline
- [x] `tests/test_m6_ingestao.py`: 20 testes para deve_excluir(), esta_expirado(), TTL_PADRAO
- [x] `tests/test_m6_adocao.py`: 6 classes de teste, uma por condição + TestDecisaoFinalGO
