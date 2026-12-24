# Design — Pesquisa: economia, inferência e confiabilidade

## Contexto
Avaliar economia real, inferência local e limites, decisão e validação, caches, observabilidade e resiliência; escolher alternativas por qualidade/custo e licença.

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

### #33 — Economia, seleção de modelos e limites de recursos
Avaliar sequência cache/regras/RAG/modelo local/remoto autorizado; medir orçamento de tokens, custos e concorrência; considerar virtual threads em I/O e limites de GPU/heap. Integrar somente contratos econômicos existentes, sem duplicar FinancialGrant.

Critérios: Telemetria por etapa e tarefa; zero chamadas pagas não autorizadas; testes de orçamento, timeout, backpressure e fallback; comparação de tokens/chamadas com qualidade equivalente; metas candidatas 25% tokens e 30% chamadas remotas, sem declarar economia não medida.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/33

### #37 — Decision Models locais — D1 Omni 600M
Avaliar DecisionModel, YesNoQuestion, ChoiceQuestion e ScoreQuestion; confirmar suporte e artefato Ollama d1-omni:600m na versão fixada. Comparar regras determinísticas, modelo pequeno e LLM local nas decisões de relevância, suficiência e roteamento.

Critérios: Dataset rotulado PT-BR/código, matriz de confusão, calibração, latência p95, RAM/VRAM e fallback; nenhuma decisão probabilística autoriza acesso, gasto ou merge. Relacionadas #30 #31 #33.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/37

### #44 — Observabilidade com Micrometer
Avaliar métricas e tracing Spring AI/Micrometer para ingestão, recuperação, modelos, ferramentas, cache, sessão e etapas do grafo; definir contrato comum de métricas.

Critérios: Métricas por tarefa e etapa (tokens disponíveis, latência, erros, chamadas, qualidade, RAM), cardinalidade limitada, testes de redaction sem prompts/segredos; custo da telemetria medido, dados ausentes marcados. Relacionadas #29 #33 #36.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/44

### #45 — Structured Output e Decision Evaluators
Avaliar saídas tipadas Java/JSON Schema, StructuredOutputValidationAdvisor e evaluators, confirmar APIs e suporte do modelo local; comparar validação determinística e avaliação probabilística.

Critérios: Fixtures de JSON inválido e schema válido semanticamente incorreto; validação independente, retries limitados por orçamento e timeout, taxa de conformidade e qualidade; avaliador não é autoridade de segurança ou merge. Relacionadas #30 #33 #36.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/45

### #51 — Jinfer — inferência local dentro da JVM
Confirmar integração comunitária, versão, licença, modelos GGUF compatíveis, JDK exigido e backends CPU/GPU. Comparar Ollama e Jinfer em processo isolado antes de considerar integração no serviço.

Critérios: Medir qualidade de embeddings/chat, cold/warm p95, throughput, heap/memória nativa/VRAM, falhas e recuperação; modelo e quantização registrados; testar JDK 21 e registrar NO-GO se incompatível. Não presumir compatibilidade do Qwen3 nem remover Ollama. Relacionadas #28 #33 #37 #41.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/51

### #52 — ONNX Runtime e embeddings locais
Avaliar TransformersEmbeddingModel/ONNX e requisitos reais de tokenizador, pooling, normalização e aceleradores. Comparar com Ollama e Jinfer, sem misturar vetores de modelos incompatíveis.

Critérios: Benchmark com corpus fixado, Recall@10/MRR, latência, RAM/VRAM, dimensionamento e reindexação; verificar licença e disponibilidade offline; fallback e isolamento de índice por modelo. Relacionadas #29 #41 e KE-M7-25.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/52

### #54 — Matryoshka Embeddings e redução dimensional
Confirmar suporte do modelo de embeddings a redução dimensional treinada; comparar 128/256/512/1024 quando disponíveis, sem truncar arbitrariamente vetores não compatíveis.

Critérios: Índices separados por modelo/dimensão, normalização consistente; medir Recall@10/MRR/nDCG por trecho, armazenamento real incluindo índices, p95 e custo de reindexação; adotar apenas se qualidade não inferior dentro do limiar definido antes dos testes. Relacionadas #29 #41 e KE-M7-25/26.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/54

### #55 — Prompt Caching e economia por prefixos
Avaliar suporte real a caching por provedor e modelo, prefixos estáveis versionados (políticas, instruções, ferramentas), métricas de leitura/escrita e impacto de invalidação.

Critérios: Comparar cache frio/quente com mesma carga, qualidade, tokens totais, tokens cacheados, latência e custo efetivamente observado quando autorizado; não confundir desconto API com cota Codex/ChatGPT; isolamento por identidade/escopo e revogação, sem envio externo não autorizado. Relacionadas #33 #42 #44 #46.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/55

### #56 — Abstração de provedores e Model Gateway
Avaliar ChatModel/EmbeddingModel e matriz de capacidades de provedores locais/remotos; propor porta de inferência em componente existente, sem criar gateway duplicado nem trocar backend automaticamente.

Critérios: Contratos tipados, fixtures offline, timeout/cancelamento/fallback, compatibilidade de mensagens e índice, telemetria por provedor; autorização econômica e de egress antes de qualquer chamada; sem fallback pago implícito; não pressupor acesso API via assinatura. Relacionadas #33 #35 #45.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/56

### #71 — Lifecycle e admissão de modelos locais
Auditar SondaEmbedding (numCtx 2048, truncate false, keepAlive 30s) e opções Ollama; comparar cold/warm, políticas keep-alive e fila compartilhada de embeddings, modelos de decisão e chat. Medir RAM/VRAM efetivas antes da admissão; coordenar com executor econômico existente.

Critérios: Fixtures de pressão de memória, concorrência, fila, timeout/cancelamento e recuperação; medir load/unload, p95, throughput, heap/VRAM, rejeições e qualidade; fallback local seguro, sem chamada paga implícita. Não confundir virtual threads com capacidade GPU. Relacionadas #33 #37 #44 #51 #52 #56.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/71

### #73 — Decision Guardrails para entradas e respostas
Confirmar DecisionGuardrailAdvisor e versão/API; avaliar defesas complementares para prompt injection, desvio de tarefa e informações sensíveis em entrada/saída. Separar de DecisionDocumentFilter e controles determinísticos autoritativos.

Critérios: Corpus adversarial benigno/malicioso, falso positivo/negativo, timeout, erro de modelo, fail-closed quando exigido pela política, redaction e telemetria segura; zero bypass de autorização/egress nas fixtures; medir custo e latência; guardrail probabilístico nunca concede acesso ou execução. Relacionadas #37 #38 #45 #46 #57 #59.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/73

### #75 — DecisionSelfRefineAdvisor e autocorreção limitada
Avaliar DecisionSelfRefineAdvisor e DecisionJudge do projeto comunitário Spring AI Decision Extensions, não do núcleo estável; confirmar API, versão, licença e integração. Comparar resposta única, correção por verificador determinístico e refinamento por avaliador local; usar tarefas delimitadas e fixtures.

Critérios: Limite experimental de até duas correções, orçamento cumulativo, timeout, detecção de ausência de progresso, cancelamento, resultados inválidos e falha do avaliador. Medir qualidade independente, tokens totais e latência; aprovação probabilística nunca substitui testes ou autoridade de merge. Nenhuma chamada paga sem autorização. Relacionadas #33 #37 #45 #57 #59 #73.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/75

### #76 — Prompt Engineering Registry e regressão de instruções
Avaliar PromptTemplate, TemplateRenderer e recursos externos; propor registro versionado em Git para prompts de engenharia, com ID, hash, finalidade, variáveis, modelo/capacidades, contrato de saída, orçamento e política de confiança. Reutilizar skills e normas existentes sem duplicar fonte normativa.

Critérios: Fixtures de renderização, variáveis ausentes/desconhecidas, escape de conteúdo não confiável, versão e rollback; comparar prompt genérico vs específico em holdout fixado com qualidade/tokens/latência; separar dados de instruções, sem permitir que template amplie escopo ou substitua OpenSpec. Relacionadas #27 #45 #48 #55 #59.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/76

### #77 — Resiliência de inferência e orçamento global de tentativas
Avaliar retries Spring AI, mecanismos Spring Framework 7 e circuit breaker Spring Cloud como candidatos (confirmar versões). Delimitar deadline, classificação de falhas, retry/backoff, concorrência e fallback lexical autorizado quando embeddings indisponíveis; distinguir falha transitória de negativa de segurança.

Critérios: Fixtures de indisponibilidade, timeout, 429/5xx, falha permanente, circuit aberto/recuperação, concorrência, cancelamento e retries aninhados; comprovar teto de chamadas e orçamento global, telemetria e fallback sem perda de autorização/procedência. Não repetir efeitos externos desconhecidos; sem fallback remoto pago implícito. Relacionadas #33 #34 #39 #44 #46 #56 #57 #61 #71.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/77
