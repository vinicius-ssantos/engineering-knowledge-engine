# Design — M16: contrato de experiência

## Contexto
Contrato independente de provedor, resultado, escopo, evidência e validade; sem armazenamento de raciocínio privado. Pode iniciar em paralelo ao bundle.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[define-task-retrieval](../define-task-retrieval/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #117 — Definir contrato interoperável de experiência de engenharia
Schema independente de provedor para tarefa, tentativa, contexto, resultado, falha, solução candidata, evidências de testes, revisão, escopo, validade e autoria; separar observação, hipótese e fato. Não armazenar chain-of-thought privado.

Critérios: Validação de schema, dedup, autorização de escrita/leitura, idempotência e versionamento; ausência de prova não vira sucesso; logs sanitizados, retenção e exclusão; contrato interoperável com AES/Runtime sem duplicar journal.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/117
