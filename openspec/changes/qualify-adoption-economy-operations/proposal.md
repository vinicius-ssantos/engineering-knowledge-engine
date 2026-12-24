# M17: adoção, economia e operação

## Why
Rollout opt-in, otimizações por ablação, resiliência, carga e recuperação. Pesquisa opcional não bloqueia alternativa simples qualificada.

## What Changes
- Abrir escopo entrega, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#122](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/122), [#123](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/123), [#124](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/124); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: [deliver-context-compiler](../deliver-context-compiler/proposal.md), [sync-authorized-sources](../sync-authorized-sources/proposal.md), [build-engineering-graph](../build-engineering-graph/proposal.md), [deliver-impact-test-intelligence](../deliver-impact-test-intelligence/proposal.md), [deliver-verified-experience-memory](../deliver-verified-experience-memory/proposal.md)
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
