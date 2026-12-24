# Pesquisa: economia, inferência e confiabilidade

## Why
Avaliar economia real, inferência local e limites, decisão e validação, caches, observabilidade e resiliência; escolher alternativas por qualidade/custo e licença.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#33](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/33), [#37](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/37), [#44](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/44), [#45](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/45), [#51](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/51), [#52](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/52), [#54](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/54), [#55](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/55), [#56](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/56), [#71](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/71), [#73](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/73), [#75](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/75), [#76](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/76), [#77](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/77); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
