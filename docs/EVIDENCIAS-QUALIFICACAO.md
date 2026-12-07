# Evidências de qualificação KE-M0

O gate lê os arquivos abaixo em `.local/qualification/`, diretório ignorado pelo Git. Os relatórios são produzidos após a criação do commit candidato e devem declarar o SHA completo desse commit. A árvore versionada deve estar limpa durante a avaliação; assim, os relatórios não precisam conter o SHA do commit que os contém.

| Arquivo | Campos atualmente lidos |
|---|---|
| `resources.json` | `commit_sha`, `scope`, `qualification`, `host_ram_available_baseline_median_bytes`, `gpu_used_increase_mib` |
| `review.json` | `commit_sha`, `status`, `query_sha256`, `author_id`, `reviewer_id` |
| `ci.json` | `commit_sha`, `jobs`, cada job com `name` e `conclusion` |

O gate exige `scope: isolated-controlled` e `qualification: QUALIFIED` para recursos; `status: REVIEWED`, identificadores distintos e hash do holdout correspondente para revisão; e os jobs `validacao (21)`, `validacao (25)` e `security` com `SUCCESS` para CI. Campos ausentes ou inconsistentes falham fechados. Não preencher campos apenas para satisfazer o gate: anexar evidências reais de medição, revisão e execução.

Essas verificações estruturais não autenticam o produtor dos relatórios, não comprovam independência dos agentes e não validam a execução remota do CI. Por isso `evidence_provenance` permanece `NOT_PROVEN` e impede GO até existir verificação reproduzível de proveniência. O relatório de saída inclui SHA candidato e SHA-256 dos arquivos lidos para permitir auditoria; esses hashes, isoladamente, não provam origem ou correção.

O protocolo de coleta de recursos está em [PROTOCOLO-RECURSOS.md](PROTOCOLO-RECURSOS.md); a decisão e as lacunas atuais estão em [DECISAO-KE-M0.md](DECISAO-KE-M0.md). Não alterar o holdout congelado para corrigir resultados; qualquer avaliação adicional deve usar conjunto separado e rastreável.
