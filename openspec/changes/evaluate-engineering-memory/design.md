# Design — Pesquisa: memória e conteúdo multimodal

## Contexto
Avaliar experiência, cache, consolidação, documentos multimodais, segurança, retenção, revogação e utilidade; não coletar raciocínio privado.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #32 — Memória de engenharia e cache com procedência
Avaliar histórico de soluções verificadas, ADRs, issues/PRs e cache por identidade autorizada, repo, SHA e versão de índice; distinguir memória semântica de sessão/checkpoint operacional.

Critérios: Testes de invalidação por revisão, isolamento de permissões, ausência de credenciais, fontes contraditórias e expiração; memória conversacional não substitui evidências; medir hit rate e redução de contexto.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/32

### #47 — Auto-Dream e consolidação de conhecimento
Avaliar projeto comunitário Spring AI Agent Utils e mecanismo Auto-Dream se disponível; extrair candidatos de tarefas concluídas e evidências qualificadas, sem promover memória gerada a fonte normativa automaticamente.

Critérios: Proveniência SHA, deduplicação, invalidação, contradições, retenção, qualidade e custo; testes de envenenamento e isolamento; validação determinística antes da promoção. Relacionadas #32 e KE-M7-20.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/47

### #60 — Multimodal RAG para evidências e diagramas
Avaliar ingestão de PDFs, diagramas, capturas de UX/UI e gráficos; comparar extração textual, descrições e embeddings multimodais quando suportados, preservando originais.

Critérios: Corpus visual autorizado e rotulado, hashes/página/região, precisão e recuperação, limites de tamanho e custo; testar conteúdo visual malicioso, segredos e isolamento; nenhuma descrição gerada vira evidência normativa sem validação. Relacionadas #32 #40 #46.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/60
