# Tasks — Pesquisa: protocolo, baseline e compatibilidade

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #27 — OpenSpec, ADRs e inventário de capacidades: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #27 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #29 — Baseline e protocolo de benchmark A/B/C: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #29 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #61 — Testcontainers e testes reais de integração: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #61 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #80 — Reconciliar baseline, evidências e gate de qualificação Java: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #80 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #81 — Qualificação contínua de versões e contratos Spring AI: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #81 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #87 — Benchmark de produtividade real dos agentes com e sem Knowledge Engine: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #87 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Obter revisão automatizada vinculada ao SHA e resolver achados materiais sem gate humano.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.
