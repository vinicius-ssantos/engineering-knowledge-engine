# Pesquisa: recuperação correta e segurança

## Why
Reproduzir falhas em fixtures; comparar controles de identidade, revisão, chunks, egress, leitura de objetos e ingestão segura. Produzir decisão por controle, não duplicar implementação M11.

## What Changes
- Abrir escopo pesquisa, status PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO.
- Cobrir [#39](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/39), [#46](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/46), [#66](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/66), [#67](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/67), [#74](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/74), [#79](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/79); critérios e refinamentos das issues continuam aplicáveis.
- Entregar artefatos, testes e evidência incremental, com alternativa simples e rollback.

## Impact
Dependências duras de fechamento: Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.
Referências de pesquisa são evidências pontuais, não bloqueio global; experimentos que exigem baseline corrigida ou consumidor real aguardam apenas esse artefato. Não concluir pesquisa por suposição. Sem produção automática.

## Governança autônoma
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.
