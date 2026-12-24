# Pesquisa: disposição das capacidades

## Why
Consolidar GO/NO-GO/ADIAR por capacidade, sem exigir adoção integral nem bloquear entregas por pesquisa não pertinente.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#36](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/36); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: [evaluate-spring-ai-agent-integration](../evaluate-spring-ai-agent-integration/proposal.md), [evaluate-trusted-retrieval](../evaluate-trusted-retrieval/proposal.md), [evaluate-context-retrieval-techniques](../evaluate-context-retrieval-techniques/proposal.md), [evaluate-agent-interoperability](../evaluate-agent-interoperability/proposal.md), [evaluate-economic-inference](../evaluate-economic-inference/proposal.md), [evaluate-engineering-memory](../evaluate-engineering-memory/proposal.md), [evaluate-structural-sync](../evaluate-structural-sync/proposal.md)
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
