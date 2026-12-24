# Design — M12: integração e prova do Context Compiler

## Contexto
Operação prepare_task_context integrada ao consumidor real, benchmark pareado e rollback. Primeira entrega de produto sem grafo ou memória obrigatórios.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[compile-evidence-context](../compile-evidence-context/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #101 — Expor operação prepare_task_context e integrar bundle ao agente
Disponibilizar contrato versionado no serviço e adaptador do consumidor existente; suportar reconsulta de evidências por identificador, frescor e feedback de insuficiência; sem inventar endpoint existente ou criar serviço público.

Critérios: Tarefa ponta a ponta consumindo bundle real no agente piloto; contrato e autorização, status explícitos, timeout e fallback; telemetria de chamadas de descoberta, tokens e uso do pacote; compatibilidade com API antiga e feature flag.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/101

### #102 — Qualificar Context Compiler em tarefas reais
Comparar sem KE, busca atual corrigida e pacote orientado a tarefa. Pré-registrar métricas por bug/feature/review/teste, selecionar corpus e testes independentes, avaliar suficiência e abstention; não depender de recursos opcionais de M14–16.

Critérios: Piloto #87 com tarefas estratificadas; qualidade não inferior a baseline dentro de margem definida e redução de descoberta/contexto mensurada; zero vazamento; decisão por tarefa/capacidade; preservar amostras falhas e custos totais; rollback para busca simples.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/102
