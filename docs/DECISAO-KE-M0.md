# Decisão de prontidão KE-M0 — NÃO QUALIFICADO

Base histórica: branch `claude/lucid-gates-62lutc`, commit `22e57b1`, em 05/12/2026. Esta evidência não está vinculada ao HEAD atual (`8b3f57b2ff79d08851fd5dd9801963eba084daa1`) e não qualifica automaticamente a branch atual.
Decisão operacional atual: **NÃO QUALIFICADO**. O GO registrado para KE-M5 é específico à estratégia vetorial e não substitui KE-M0.

## Gate executável

O gate Python citado em versões anteriores (`scripts/qualificar_m0.py`) não existe no HEAD atual. O `QualificationRunner` Java lê relatórios externos em `.local/qualification/`, verifica o SHA declarado, o hash das consultas e alguns campos de CI, revisão e recursos. Esses campos são declarações locais: não comprovam por si a origem dos dados nem a independência da revisão. O check `evidence_provenance` permanece `NOT_PROVEN`, impedindo GO até que a proveniência seja verificada de forma reproduzível.

O resultado histórico M5 não comprova o desempenho do candidato atual. O check `current_benchmark_metrics` exige `.local/qualification/benchmark.json` com `commit_sha`, `query_sha256`, `decision`, `recall_at_10` e `p95_quente_ms`; esse check valida somente esses campos e limites, não os demais critérios do benchmark nem a autenticidade da medição. O relatório deve ser produzido após o commit candidato e permanece sujeito à verificação de proveniência.

O check `holdout_integrity` executa o verificador de trechos sobre os snapshots em `.local/pilot/`. Ausência de clones, manifesto inválido ou divergência de hash bloqueiam a decisão. O check não comprova relevância ou independência da revisão.

Os jobs de compilação e integração fazem checkout explícito do SHA da branch em pull requests; o checkout padrão de PR pode corresponder ao merge temporário, e execuções anteriores a essa configuração não demonstram que o código da branch foi testado isoladamente. O job separado `validacao-merge` testa o merge temporário com a base; ambos verificam o SHA efetivo antes dos testes.

O relatório externo `resources.json` deve declarar `ram_incremental_peak_bytes` além dos campos de RAM livre, VRAM, escopo e SHA. O relatório `ci-impact.json` declara `commit_sha`, `scope` e `pairs`; cada par informa `baseline_ms`, `concurrent_ms`, `baseline_success`, `concurrent_success` e `order` (`baseline-first` ou `concurrent-first`). O gate exige cinco pares bem-sucedidos com ordem alternada e mediana dos quocientes até 1,05. Esses checks não autenticam os relatórios nem comprovam workload, amostras de pré-verificação e isolamento; sua aprovação é parcial.

## Evidências disponíveis e lacunas

| Check | Resultado | Critério |
|-------|-----------|---------|
| `integridade_artefatos` | PARCIAL | Há validadores, mas o gate Python referenciado não existe no HEAD atual; revalidar artefatos na branch atual. |
| `embedding_real` | EVIDÊNCIA HISTÓRICA | `benchmark/sonda-ollama-2048.json`; precisa confirmar vínculo ao estado/commit avaliado. |
| `avaliacao_separada` | PARCIAL | 50 consultas congeladas; `manifesto-revisao-local.json` está `PREPARED_NOT_REVIEWED`. |
| `baseline_remoto` | BLOQUEADO_DOCUMENTADO | `BLOCKED_CONTENT_TRUST`; registrar como não comparável. |
| `revisao_semantica_independente` | NOT_PROVEN | `REVISAO-SEMANTICA-HOLDOUT.md` afirma que a revisão disponível não prova independência do produtor. Hash igual comprova integridade, não independência. |
| `recursos_e_ci` | PARCIAL | Medição de 05/12 é observacional e feita em host compartilhado. Há registro anterior de interrupção pelo guard de RAM. Executar novamente com escopo controlado; CI remoto atual da PR #25 não está qualificado. |
| `vinculo_verificavel_evidencia_produtor` | PARCIAL | Hash da consulta está registrado; isso não comprova identidade nem independência do produtor/revisor. |

Bloqueadores: revisão independente verificável; medição controlada de recursos; validação dos artefatos no SHA atual; gates CI e estado de integração da PR. Decisão: **NÃO QUALIFICADO**.

## Correção da interpretação anterior

1. `benchmark/decisao-m5.json` sustenta GO para a estratégia vetorial segundo os thresholds registrados, não uma aprovação completa KE-M0.
2. O SHA-256 das consultas assegura que o conjunto revisado corresponde ao conjunto congelado; não demonstra independência da revisão.
3. O resultado automatizado 49 CORRETO, 1 DUVIDOSO é evidência auxiliar, não revisão independente verificada.
4. O CI histórico da PR #18 não substitui os checks da PR #25. No SHA `b33d6262d6c86349e89df7b156981fbf7bcec3fb`, JDK 21 e 25 passaram; Dependency Review falhou com 403, também reproduzido em consulta direta. A documentação oficial da action restringe repositórios privados aos que têm GitHub Advanced Security, mas a resposta não comprova qual restrição causou o erro. O gate permanece pendente até a causa ser resolvida e o check passar no SHA final.

## Escopo

Gate de prontidão do protótipo. Não concede autorização de produção nem executa merge automático. Manter NO-GO até que todos os bloqueadores acima tenham evidência reproduzível vinculada ao SHA candidato.
