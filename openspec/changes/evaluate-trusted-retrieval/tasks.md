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
- [ ] Obter revisão automatizada vinculada ao SHA e resolver achados materiais sem gate humano.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.
