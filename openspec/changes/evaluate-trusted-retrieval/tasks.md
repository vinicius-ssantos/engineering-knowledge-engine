# Tasks — Pesquisa: recuperação correta e segurança

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #39 — Recuperação por chunk e correção do ranking atual: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #39 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #46 — Segurança e isolamento de memória/cache e API: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #46 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #66 — Ingestão imutável e integridade de snapshots Git SHA: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #66 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #67 — VectorStoreRetriever e segregação de permissões: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #67 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #74 — ToolContext e identidade autenticada nas ferramentas: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #74 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #79 — Ingestão segura de documentos e limites de processamento: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #79 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #39: SAI-04, SAI-06, KE-E01, K-Q06, K-Q08. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #46: SAI-14, KE-E11, K-Q02, K-Q03, K-Q10, K-Q14. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #66: SAI-02, SAI-03, K-Q01. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #67: SAI-04, K-Q02, K-Q07. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #74: SAI-12, SAI-13, K-Q02, K-Q03, K-Q09, K-Q10, K-Q13. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #79: SAI-03. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
