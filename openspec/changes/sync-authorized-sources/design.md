# Design — M13: sincronização incremental

## Contexto
Registro opt-in, diff Git, gerações atômicas, eventos/reconciliação, frescor, histórico e invalidação; qualificar piloto. Pode avançar junto a M11/M12.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[deliver-trusted-retrieval](../deliver-trusted-retrieval/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #103 — Registro de fontes e política de sincronização autorizada
Cadastrar repos, refs, tipos de conteúdo, dono/escopo, retenção, frequência, limites e estado; opt-in explícito e reconciliação com Git/Gateway; não varrer workspace arbitrariamente.

Critérios: Fixtures repo revogado, fonte removida, ref alterada, segredo e tipo proibido; inventário auditável sem credencial; operações de registro/listagem e revogação autorizadas; política fail-closed.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/103

### #104 — Implementar ingestão incremental Git e reutilização de embeddings
Usar Git CLI ou JGit compatível qualificado, diff de árvores/blobs, transformação versionada e cache por conteúdo/modelo/transformador com escopo; resolver adição/remoção/rename e histórico. Reaproveitar #41 #66 #82; não exigir Spring Batch.

Critérios: Full scan versus incremental equivalentes por geração; testes de branches divergentes, rename, conteúdo igual com contexto diferente, restart, blobs ausentes, digest alterado; medir chamadas evitadas e custo real; rollback full scan.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/104

### #105 — Implementar eventos, fila durável, reconciliação e publicação atômica
Consumir eventos autorizados de mudança (polling/reconciliação como fallback), fila persistente e idempotente, geração staging/ativa, retry limitado, fencing quando necessário; sem duplicar executor de agentes ou broker obrigatório.

Critérios: Evento duplicado/fora de ordem, crash antes/depois do commit, indisponibilidade, backlog, atualização concorrente, geração incompleta invisível; publicar somente após validação; recuperar ou rollback de geração; revogação imediata no acesso.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/105

### #106 — Entregar frescor, histórico as-of e invalidação de conhecimento
Expor geração ativa, SHA, atraso observado, estado stale e consulta histórica por revisão; invalidar caches, bundles, relações e memórias afetadas; DAG Git e autorização atual prevalecem.

Critérios: Fixtures refs divergentes, reindexação, revogação, eventos atrasados, referências antigas; sem cache stale autorizado indevidamente; metas candidatas p95 de atualização ≤5min para mudanças pequenas em ambiente piloto, medir tamanho e condições; recuperação e retenção testadas.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/106

### #107 — Qualificar sincronização contínua em repositórios piloto
Executar mudanças autorizadas em fixtures e piloto, comparar conteúdo com Git, observar latência de atualização, chamadas de embedding, custo e recuperação; habilitar opt-in por repo após gates.

Critérios: No mínimo dois repos autorizados ou declarar bloqueio, sequência de commits/renames/revogação, zero publicação parcial e divergência de SHA; registrar p50/p95 de frescor, eficiência e rollback; operação não depende de revisão humana.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/107
