# Tasks — Pesquisa: ingestão, arquitetura e grafo

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [ ] #63 — GraphRAG e grafo de dependências de engenharia: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #63 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #82 — Spring Batch 6.1 para ingestão reiniciável e gerações atômicas: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #82 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #83 — Eventos transacionais de conhecimento e invalidação confiável: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #83 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #84 — Arquitetura modular verificável com Spring Modulith: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #84 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #85 — OpenRewrite LST e análise semântica tipada de código Java: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #85 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #86 — Recuperação temporal e histórico verificável de conhecimento: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #86 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #63: SAI-07, KE-E06. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #82: SAI-03, SAI-18, KE-E08, K-Q04. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #85: KE-E02. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
