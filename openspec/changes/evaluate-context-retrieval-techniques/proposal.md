# Pesquisa: qualidade do contexto e ranking

## Why
Comparar alternativas leves e avançadas sobre baseline corrigida, por ablação; só promover candidatos com benefício medido. Evidências da M11/12 podem ser usadas sem aguardar conclusão global.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#31](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/31), [#38](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/38), [#40](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/40), [#41](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/41), [#53](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/53), [#64](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/64), [#65](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/65), [#68](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/68), [#69](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/69), [#70](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/70), [#72](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/72), [#78](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/78), [#88](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/88), [#89](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/89), [#90](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/90); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
