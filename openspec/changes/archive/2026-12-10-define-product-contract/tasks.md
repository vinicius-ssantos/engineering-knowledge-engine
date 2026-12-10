# Tasks — M11: contrato de produto

## 1. Preparação e decisão autônoma
- [x] Conferir HEAD, dependências e critérios atuais; registrar evidências de entrada e ADRs necessários.
- [x] Pré-registrar estratégia, testes, limites e rollback; validar OpenSpec strict sem interação humana.

## 2. Entregas rastreáveis
- [x] #91 — Definir contrato de produto, OpenSpec e critérios de operação: executar o escopo definido em design/spec e na issue, com alternativas e rollback.
- [x] #91 — validar critérios e refinamentos da issue, registrar evidência no SHA e decisão por capacidade; não concluir item bloqueado ou não testado como PASS.

## 3. Qualificação e encerramento
- [x] Executar openspec validate para esta change em modo strict e os testes aplicáveis; guardar comandos, SHA e saídas reais.
- [x] Obter revisão automatizada vinculada ao SHA e resolver achados materiais sem gate humano.
- [x] Registrar GO/NO-GO/ADIAR por requisito, limitações e rollback. Integrar e arquivar somente após qualificação técnica; atualizar roadmap e issues sem confundir especificação com entrega.

## Evidencia de qualificacao do contrato
- OpenSpec strict da change: PASS; verificacao automatizada dos seis requisitos KE-C01 a KE-C06, matriz e politica versionada: PASS; git diff --cached --check: PASS. Escopo exclusivo de especificacao; testes de implementacao #92-#96 continuam pendentes. Revisao e CI no SHA da PR sao exigidos antes do merge e fechamento da issue.
