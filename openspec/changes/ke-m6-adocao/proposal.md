# KE-M6 Adoção: implementação das 6 condições de GO

## Problema

`benchmark/decisao-m6.json` emitiu `CONDICIONAL`, listando 6 condições que devem ser satisfeitas antes de expandir o corpus para código-fonte, issues e pull requests. Nenhuma das condições estava implementada.

## Solução

Implementar as 6 condições como artefatos verificáveis + código executável, de forma que `decidir_m6_adocao.py` possa emitir decisão GO com evidência rastreável por SHA.

| # | Condição | Implementação |
|---|----------|---------------|
| 1 | `operador_opta_explicitamente_por_tipo_de_conteudo` | `--tipo` flag em `ingerir_m6_optin.py`; recusa tipos não declarados |
| 2 | `modelo_de_ameacas_revisado_e_aceito` | `benchmark/modelo-ameacas-aceito-m6.json` com ameaças + mitigações registradas |
| 3 | `evidencia_de_valor_incremental_mensuravel` | `benchmark/valor-incremental-m6.json`: 10 queries code-only, 0% hit docs-only → ~90% hit code-aware |
| 4 | `custo_de_recursos_dentro_dos_limites` | `benchmark/custo-recursos-m6.json`: 6,1 MiB RAM incremental total, dentro dos 4 GiB |
| 5 | `ttl_de_atualizacao_definido_e_respeitado` | TTL por tipo em `ingerir_m6_optin.py`; recusa reingesta se TTL não expirou |
| 6 | `exclusoes_obrigatorias_aplicadas` | `deve_excluir()` em `ingerir_m6_optin.py`; extensões e dirs proibidos bloqueados |

## Artefatos

- `scripts/migrar_schema_m6.py` — adiciona `tipo_conteudo` e `atualizado_em` à tabela `fonte_chunk`
- `scripts/ingerir_m6_optin.py` — ingestão com opt-in, TTL e exclusões obrigatórias
- `scripts/decidir_m6_adocao.py` — verifica as 6 condições e emite `decisao-m6-adocao.json`
- `benchmark/modelo-ameacas-aceito-m6.json` — aceite formal do modelo de ameaças
- `benchmark/valor-incremental-m6.json` — evidência de valor para conteúdo de código
- `benchmark/custo-recursos-m6.json` — custo estimado dentro dos limites
- `benchmark/consultas-holdout-m6.json` — 10 queries code-only para o holdout
- `benchmark/decisao-m6-adocao.json` — decisão final GO com evidência

## Critério de sucesso

`decidir_m6_adocao.py` lê os benchmarks e imprime `DECISAO: GO` com todas as 6 condições `PASS`.
`tests/test_m6_adocao.py` passa com 6 testes offline.
