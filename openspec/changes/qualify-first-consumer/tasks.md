# Tasks — M11: serviço e primeiro consumidor

## 1. Preparação e decisão autônoma
- [ ] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [ ] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [x] #94 — Empacotar serviço operacional local e diagnóstico de saúde: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [x] #94 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #95 — Integrar primeiro consumidor real via Repo Research/AES: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #95 — verificar no E2E a identidade atestada pelo Gateway (item BLOCKED herdado da #93).
- [ ] #95 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.
- [ ] #96 — Qualificar baseline Java e piloto operacional: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [ ] #96 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

### Evidência de #94

GO restrito ao serviço local da revisão 1de4dda7534fb4462abc7908106e02001055dd30. Consulte [o relatório de falhas isoladas](../../../benchmark/evidencia-ke-m11-falhas-isoladas.json) e [o procedimento de reprodução](../../../docs/OPERACAO-KE-M11.md). O aceite do consumidor, a decisão de adoção e o fechamento da change seguem pendentes das respectivas dependências.

## 3. Qualificação e encerramento
- [ ] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [ ] Conferir o próprio diff e o CI vinculados ao SHA e resolver achados materiais, sem revisor independente.
- [ ] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Refinamentos Spring AI V2 (rastreabilidade, nao duplicar tarefas)
- #94: SAI-05, K-Q06, K-Q17. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #95: SAI-06, SAI-12, K-Q18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
- #96: SAI-05, SAI-06, SAI-20, K-Q17, K-Q18. Aplicar aceites correspondentes na matriz docs/especificacoes/RASTREABILIDADE-KE-V2.md; preservar controles e decisao por evidencias.
