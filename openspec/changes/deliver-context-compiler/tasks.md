# Tasks — M12: integração e prova do Context Compiler

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #101 — Expor operação prepare_task_context e integrar bundle ao agente: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #101 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #102 — Qualificar Context Compiler em tarefas reais: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #102 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #101: SAI-10, SAI-12, K-Q18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #102: SAI-10, SAI-19, SAI-20, KE-E10, K-Q18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
