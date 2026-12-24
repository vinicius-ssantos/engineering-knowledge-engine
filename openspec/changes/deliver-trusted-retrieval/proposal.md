# M11: recuperação e autorização confiáveis

## Why
Corrigir chunk/ranking/SQL e implementar autorização, snapshot e egress; testes reais e negativos. Aplicar resultados pertinentes de R1 e fixtures R0, sem esperar pesquisa global.

## What Changes
- Abrir escopo entrega, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#92](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/92), [#93](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/93); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: [define-product-contract](../archive/2026-12-10-define-product-contract/proposal.md)
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
