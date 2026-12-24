# Pesquisa: ingestão, arquitetura e grafo

## Why
Comparar sync, eventos, temporalidade, modularidade e relações estruturais; PostgreSQL e Java simples como alternativas; sem infraestrutura obrigatória.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#63](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/63), [#82](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/82), [#83](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/83), [#84](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/84), [#85](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/85), [#86](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/86); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
