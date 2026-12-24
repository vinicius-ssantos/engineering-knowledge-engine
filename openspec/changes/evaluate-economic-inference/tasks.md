# Tasks — Pesquisa: economia, inferência e confiabilidade

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #33 — Economia, seleção de modelos e limites de recursos: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #33 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #37 — Decision Models locais — D1 Omni 600M: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #37 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #44 — Observabilidade com Micrometer: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #44 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #45 — Structured Output e Decision Evaluators: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #45 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #51 — Jinfer — inferência local dentro da JVM: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #51 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #52 — ONNX Runtime e embeddings locais: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #52 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #54 — Matryoshka Embeddings e redução dimensional: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #54 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #55 — Prompt Caching e economia por prefixos: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #55 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #56 — Abstração de provedores e Model Gateway: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #56 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #71 — Lifecycle e admissão de modelos locais: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #71 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #73 — Decision Guardrails para entradas e respostas: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #73 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #75 — DecisionSelfRefineAdvisor e autocorreção limitada: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #75 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #76 — Prompt Engineering Registry e regressão de instruções: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #76 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #77 — Resiliência de inferência e orçamento global de tentativas: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #77 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #33: SAI-05, SAI-11. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #37: SAI-09, SAI-19, KE-E05. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #44: SAI-05, SAI-11. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #45: SAI-10, SAI-19, K-Q09, K-Q11. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #51: SAI-18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #52: SAI-18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #54: SAI-18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #56: SAI-17. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #71: SAI-18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #73: SAI-09, SAI-19, K-Q10. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #75: SAI-11, SAI-19. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #77: SAI-05, SAI-11, K-Q11. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
