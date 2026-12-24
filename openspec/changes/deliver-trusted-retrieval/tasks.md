# Tasks — M11: recuperação e autorização confiáveis

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [x] #92 — Entregar recuperação correta por trecho, revisão e ranking: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [x] #92 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #93 — Entregar fronteira de autorização, snapshot e egress confiáveis: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #93 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

Evidências de #92 e limites das comparações opcionais em [Ranking KE-M11](../../../docs/RANKING-KE-M11.md).

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #92: SAI-02, SAI-04, SAI-06, KE-E01, K-Q01, K-Q05, K-Q06, K-Q07, K-Q08. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #93: SAI-04, K-Q01, K-Q02, K-Q03, K-Q10. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
