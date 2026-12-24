# Pesquisa: agentes, sessões e interoperabilidade

## Why
Laboratório isolado e contratos; comparar Java simples, Agent e candidatos externos; checkpoints, propagação, autorização, limites e replay, sem segundo executor.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#28](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/28), [#30](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/30), [#34](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/34), [#35](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/35), [#42](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/42), [#43](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/43), [#48](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/48), [#49](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/49), [#50](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/50), [#57](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/57), [#58](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/58), [#59](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/59); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
