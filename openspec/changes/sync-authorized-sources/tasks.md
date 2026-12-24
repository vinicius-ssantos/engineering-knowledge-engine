# Tasks — M13: sincronização incremental

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #103 — Registro de fontes e política de sincronização autorizada: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #103 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #104 — Implementar ingestão incremental Git e reutilização de embeddings: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #104 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #105 — Implementar eventos, fila durável, reconciliação e publicação atômica: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #105 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #106 — Entregar frescor, histórico as-of e invalidação de conhecimento: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #106 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #107 — Qualificar sincronização contínua em repositórios piloto: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #107 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #103: SAI-03. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #104: SAI-02, SAI-03, SAI-18, KE-E08, K-Q04, K-Q05. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #105: SAI-03, SAI-18, KE-E08, K-Q04. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #106: K-Q03, K-Q14. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #107: SAI-20. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
