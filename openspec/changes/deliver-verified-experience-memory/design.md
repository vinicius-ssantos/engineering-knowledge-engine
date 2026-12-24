# Design — M16: memória de experiência

## Contexto
Capturar, consolidar, expirar e recuperar experiências verificadas; provar interoperabilidade e valor com holdout isolado.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[define-experience-contract](../define-experience-contract/proposal.md), [sync-authorized-sources](../sync-authorized-sources/proposal.md), [deliver-context-compiler](../deliver-context-compiler/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #118 — Implementar captura de experiências verificadas pós-tarefa
Adaptar eventos de resultado de tarefa autorizados (testes e evidências, não relato isolado), registrar falhas e soluções candidatas, separar dados de instruções e restringir promoção ao conhecimento reutilizável.

Critérios: Fixtures teste falho, resultado falsificado, evento repetido, commit divergente, segredo e prompt injection; promoção determinística somente com evidência requerida; sem mutação de pesos, sem autorização derivada de memória; rollback captura off.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/118

### #119 — Implementar consolidação, contradições e expiração de experiências
Agrupar experiências equivalentes por procedência, detectar conflitantes e obsoletas, invalidar por revisão/revogação, manter histórico e rollback. Auto-Dream/local LLM apenas candidato qualificado; regras determinísticas primeiro.

Critérios: Fixtures lição antiga contradita, escopos distintos, exclusão, feedback malicioso e repetição; nenhuma promoção normativa automática; evidência rastreável, retenção e limites, medir custo de consolidação.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/119

### #120 — Integrar recuperação de experiências ao Context Compiler
Selecionar experiências relevantes por tarefa, compatibilidade de versão e escopo, incluir solução/falha e evidências como sinais não normativos; evitar vazamento de holdout e repetição automática de ações.

Critérios: Comparar sem memória vs memória recuperada em tarefas temporais isoladas; medir erros repetidos, qualidade, tokens e custo; testar experiência revogada/obsoleta/incompatível; fallback sem memória.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/120

### #121 — Qualificar memória compartilhada entre consumidores independentes
Demonstrar experiência registrada por um consumidor e recuperada por outro autorizado, sem dependência de modelo/provedor; promover somente se ganho e isolamento forem demonstrados.

Critérios: Dois consumidores autorizados ou NOT_TESTED, teste positivo/negativo de escopo, replay, retenção e revogação; ablação de qualidade e custo por sucesso; backup/restore e desativação, nenhum fine-tuning implícito.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/121
