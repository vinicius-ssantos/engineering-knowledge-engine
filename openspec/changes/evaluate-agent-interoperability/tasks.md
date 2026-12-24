# Tasks — Pesquisa: agentes, sessões e interoperabilidade

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #28 — Laboratório de compatibilidade Spring AI Agent: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #28 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #30 — Agentes tipados e grafos determinísticos: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #30 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #34 — Checkpointing e execução durável: limites e recuperação: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #34 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #35 — Interoperabilidade MCP/A2A e fronteiras de orquestração: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #35 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #42 — Tool Search e integração conceitual com Gateway: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #42 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #43 — Session API e compactação de contexto: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #43 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #48 — Agent Skills e carregamento sob demanda: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #48 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #49 — ACP Harness Client: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #49 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #50 — Compatibilidade com Modern MCP: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #50 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #57 — Tool Call Limits e controle de execução: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #57 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #58 — Message Parts e interoperabilidade de sessões: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #58 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #59 — Advisors API e políticas transversais: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #59 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #28: SAI-16, KE-E12, K-Q15. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #30: SAI-16, KE-E12, K-Q15. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #34: SAI-16, KE-E12, K-Q15. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #35: SAI-12, SAI-17. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #42: SAI-13, K-Q13. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #43: SAI-14, KE-E11, K-Q14. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #48: SAI-15. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #49: SAI-17. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #50: SAI-12, SAI-13. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #57: SAI-11, SAI-13, SAI-16. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #58: SAI-14, KE-E11, K-Q14. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #59: SAI-11, SAI-16, K-Q11. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
