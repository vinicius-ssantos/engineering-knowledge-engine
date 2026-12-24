# Pesquisa: protocolo, baseline e compatibilidade

## Why
Pré-registrar protocolo, versões, riscos, fixtures e evidência histórica; reproduzir baseline original/corrigida e benchmark downstream à medida que entregas existam. Não bloquear correções pelo fechamento desta change.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#27](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/27), [#29](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/29), [#61](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/61), [#80](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/80), [#81](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/81), [#87](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/87); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
