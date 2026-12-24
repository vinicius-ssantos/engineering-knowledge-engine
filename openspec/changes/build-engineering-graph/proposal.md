# M14: grafo e inteligência estrutural

## Why
Grafo com procedência de símbolos, contratos, requisitos, ADRs, testes e consumidores; integrar GraphRAG com limites e prova de valor; não exigir banco novo.

## What Changes
- Abrir escopo entrega, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#108](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/108), [#109](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/109), [#110](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/110), [#111](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/111), [#112](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/112); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: [sync-authorized-sources](../sync-authorized-sources/proposal.md), [compile-evidence-context](../compile-evidence-context/proposal.md)
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
