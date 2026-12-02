# ADR 0003 — Autonomia sem gate humano

Estado: Aceita como diretriz do proprietário em 02/12/2026; enforcement remoto ainda não qualificado.

## Decisão
Nenhum gate humano obrigatório em desenvolvimento, revisão, merge, qualificação ou promoção de milestone. Agentes podem implementar, revisar e validar dentro das permissões concedidas. Substituir aprovação subjetiva por critérios verificáveis, testes, análise de segurança, evidência vinculada ao SHA e decisão automatizada fail-closed. Revisão por agente não é aprovação humana e não substitui testes. Não remover autorização de infraestrutura, controles externos, isolamento ou consentimento para acesso a recursos privados.

## Limitação
A branch main está desprotegida; consulta de rulesets privados retornou HTTP 403 (plano GitHub). O fluxo por PR e CI é convenção até existir enforcement remoto ou autoridade Git qualificada. Não alegar proteção inexistente; não tornar o repositório público. Avaliar Git Authority Platform somente após sua qualificação.
