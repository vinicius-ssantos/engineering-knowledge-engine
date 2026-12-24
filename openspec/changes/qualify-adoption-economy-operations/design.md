# Design — M17: adoção, economia e operação

## Contexto
Rollout opt-in, otimizações por ablação, resiliência, carga e recuperação. Pesquisa opcional não bloqueia alternativa simples qualificada.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[deliver-context-compiler](../deliver-context-compiler/proposal.md), [sync-authorized-sources](../sync-authorized-sources/proposal.md), [build-engineering-graph](../build-engineering-graph/proposal.md), [deliver-impact-test-intelligence](../deliver-impact-test-intelligence/proposal.md), [deliver-verified-experience-memory](../deliver-verified-experience-memory/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #122 — Definir matriz de adoção e rollout multirrepositório
Planejar consumidores AES, Gateway/Repo Research, Runtime, Workspace, Git Authority e aplicativos piloto, distinguindo integração real de recomendação; contratos, opt-in, migração e ownership por repo. Sem alterar outros repos sem autorização.

Critérios: Matriz consumidor→caso→contrato→evidência→responsável; pelo menos dois consumidores e três repos autorizados como meta piloto, não alegar se bloqueado; compatibilidade, feature flags, rollback e telemetria real.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/122

### #123 — Implementar otimizações econômicas selecionadas por evidência
Selecionar somente candidatos GO das pesquisas #33/#38/#41/#51–55/#68–72/#88–90; otimizar ranking, cache, embeddings, contexto e modelos em ablações; manter seletor econômico externo como autoridade.

Critérios: Medir custo total por sucesso, recursos, tokens, chamadas, cache e latência com holdout e limites pré-fixados; zero chamadas pagas não autorizadas; rollback individual e NO-GO para tecnologia sem ganho incremental.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/123

### #124 — Qualificar escalabilidade, resiliência e operação contínua
Testar carga representativa de repos/consultas e concorrência, fila, p95/p99, RAM/VRAM/disco, disponibilidade, backup/restore, degradação e recuperação; SLOs por operação e alertas sanitizados. Sem infraestrutura nova obrigatória.

Critérios: Teste de carga pré-registrado, falha DB/modelo/eventos, revogação, restauração, limpeza, limites de recursos e custo; registro de saturação e recuperação; não confundir CI com produção; manter rollback e runbook.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/124
