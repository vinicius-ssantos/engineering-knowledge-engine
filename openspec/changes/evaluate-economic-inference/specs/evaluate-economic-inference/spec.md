## ADDED Requirements

### Requirement: KE-33 Economia, seleção de modelos e limites de recursos
O Knowledge Engine SHALL satisfazer o escopo de #33 nesta change: Avaliar sequência cache/regras/RAG/modelo local/remoto autorizado; medir orçamento de tokens, custos e concorrência; considerar virtual threads em I/O e limites de GPU/heap. Integrar somente contratos econômicos existentes, sem duplicar FinancialGrant.

#### Scenario: Qualificação de KE-33
- **WHEN** o escopo de #33 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Telemetria por etapa e tarefa; zero chamadas pagas não autorizadas; testes de orçamento, timeout, backpressure e fallback; comparação de tokens/chamadas com qualidade equivalente; metas candidatas 25% tokens e 30% chamadas remotas, sem declarar economia não medida.

### Requirement: KE-37 Decision Models locais — D1 Omni 600M
O Knowledge Engine SHALL satisfazer o escopo de #37 nesta change: Avaliar DecisionModel, YesNoQuestion, ChoiceQuestion e ScoreQuestion; confirmar suporte e artefato Ollama d1-omni:600m na versão fixada. Comparar regras determinísticas, modelo pequeno e LLM local nas decisões de relevância, suficiência e roteamento.

#### Scenario: Qualificação de KE-37
- **WHEN** o escopo de #37 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Dataset rotulado PT-BR/código, matriz de confusão, calibração, latência p95, RAM/VRAM e fallback; nenhuma decisão probabilística autoriza acesso, gasto ou merge. Relacionadas #30 #31 #33.

### Requirement: KE-44 Observabilidade com Micrometer
O Knowledge Engine SHALL satisfazer o escopo de #44 nesta change: Avaliar métricas e tracing Spring AI/Micrometer para ingestão, recuperação, modelos, ferramentas, cache, sessão e etapas do grafo; definir contrato comum de métricas.

#### Scenario: Qualificação de KE-44
- **WHEN** o escopo de #44 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Métricas por tarefa e etapa (tokens disponíveis, latência, erros, chamadas, qualidade, RAM), cardinalidade limitada, testes de redaction sem prompts/segredos; custo da telemetria medido, dados ausentes marcados. Relacionadas #29 #33 #36.

### Requirement: KE-45 Structured Output e Decision Evaluators
O Knowledge Engine SHALL satisfazer o escopo de #45 nesta change: Avaliar saídas tipadas Java/JSON Schema, StructuredOutputValidationAdvisor e evaluators, confirmar APIs e suporte do modelo local; comparar validação determinística e avaliação probabilística.

#### Scenario: Qualificação de KE-45
- **WHEN** o escopo de #45 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures de JSON inválido e schema válido semanticamente incorreto; validação independente, retries limitados por orçamento e timeout, taxa de conformidade e qualidade; avaliador não é autoridade de segurança ou merge. Relacionadas #30 #33 #36.

### Requirement: KE-51 Jinfer — inferência local dentro da JVM
O Knowledge Engine SHALL satisfazer o escopo de #51 nesta change: Confirmar integração comunitária, versão, licença, modelos GGUF compatíveis, JDK exigido e backends CPU/GPU. Comparar Ollama e Jinfer em processo isolado antes de considerar integração no serviço.

#### Scenario: Qualificação de KE-51
- **WHEN** o escopo de #51 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Medir qualidade de embeddings/chat, cold/warm p95, throughput, heap/memória nativa/VRAM, falhas e recuperação; modelo e quantização registrados; testar JDK 21 e registrar NO-GO se incompatível. Não presumir compatibilidade do Qwen3 nem remover Ollama. Relacionadas #28 #33 #37 #41.

### Requirement: KE-52 ONNX Runtime e embeddings locais
O Knowledge Engine SHALL satisfazer o escopo de #52 nesta change: Avaliar TransformersEmbeddingModel/ONNX e requisitos reais de tokenizador, pooling, normalização e aceleradores. Comparar com Ollama e Jinfer, sem misturar vetores de modelos incompatíveis.

#### Scenario: Qualificação de KE-52
- **WHEN** o escopo de #52 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Benchmark com corpus fixado, Recall@10/MRR, latência, RAM/VRAM, dimensionamento e reindexação; verificar licença e disponibilidade offline; fallback e isolamento de índice por modelo. Relacionadas #29 #41 e KE-M7-25.

### Requirement: KE-54 Matryoshka Embeddings e redução dimensional
O Knowledge Engine SHALL satisfazer o escopo de #54 nesta change: Confirmar suporte do modelo de embeddings a redução dimensional treinada; comparar 128/256/512/1024 quando disponíveis, sem truncar arbitrariamente vetores não compatíveis.

#### Scenario: Qualificação de KE-54
- **WHEN** o escopo de #54 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Índices separados por modelo/dimensão, normalização consistente; medir Recall@10/MRR/nDCG por trecho, armazenamento real incluindo índices, p95 e custo de reindexação; adotar apenas se qualidade não inferior dentro do limiar definido antes dos testes. Relacionadas #29 #41 e KE-M7-25/26.

### Requirement: KE-55 Prompt Caching e economia por prefixos
O Knowledge Engine SHALL satisfazer o escopo de #55 nesta change: Avaliar suporte real a caching por provedor e modelo, prefixos estáveis versionados (políticas, instruções, ferramentas), métricas de leitura/escrita e impacto de invalidação.

#### Scenario: Qualificação de KE-55
- **WHEN** o escopo de #55 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar cache frio/quente com mesma carga, qualidade, tokens totais, tokens cacheados, latência e custo efetivamente observado quando autorizado; não confundir desconto API com cota Codex/ChatGPT; isolamento por identidade/escopo e revogação, sem envio externo não autorizado. Relacionadas #33 #42 #44 #46.

### Requirement: KE-56 Abstração de provedores e Model Gateway
O Knowledge Engine SHALL satisfazer o escopo de #56 nesta change: Avaliar ChatModel/EmbeddingModel e matriz de capacidades de provedores locais/remotos; propor porta de inferência em componente existente, sem criar gateway duplicado nem trocar backend automaticamente.

#### Scenario: Qualificação de KE-56
- **WHEN** o escopo de #56 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Contratos tipados, fixtures offline, timeout/cancelamento/fallback, compatibilidade de mensagens e índice, telemetria por provedor; autorização econômica e de egress antes de qualquer chamada; sem fallback pago implícito; não pressupor acesso API via assinatura. Relacionadas #33 #35 #45.

### Requirement: KE-71 Lifecycle e admissão de modelos locais
O Knowledge Engine SHALL satisfazer o escopo de #71 nesta change: Auditar SondaEmbedding (numCtx 2048, truncate false, keepAlive 30s) e opções Ollama; comparar cold/warm, políticas keep-alive e fila compartilhada de embeddings, modelos de decisão e chat. Medir RAM/VRAM efetivas antes da admissão; coordenar com executor econômico existente.

#### Scenario: Qualificação de KE-71
- **WHEN** o escopo de #71 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures de pressão de memória, concorrência, fila, timeout/cancelamento e recuperação; medir load/unload, p95, throughput, heap/VRAM, rejeições e qualidade; fallback local seguro, sem chamada paga implícita. Não confundir virtual threads com capacidade GPU. Relacionadas #33 #37 #44 #51 #52 #56.

### Requirement: KE-73 Decision Guardrails para entradas e respostas
O Knowledge Engine SHALL satisfazer o escopo de #73 nesta change: Confirmar DecisionGuardrailAdvisor e versão/API; avaliar defesas complementares para prompt injection, desvio de tarefa e informações sensíveis em entrada/saída. Separar de DecisionDocumentFilter e controles determinísticos autoritativos.

#### Scenario: Qualificação de KE-73
- **WHEN** o escopo de #73 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Corpus adversarial benigno/malicioso, falso positivo/negativo, timeout, erro de modelo, fail-closed quando exigido pela política, redaction e telemetria segura; zero bypass de autorização/egress nas fixtures; medir custo e latência; guardrail probabilístico nunca concede acesso ou execução. Relacionadas #37 #38 #45 #46 #57 #59.

### Requirement: KE-75 DecisionSelfRefineAdvisor e autocorreção limitada
O Knowledge Engine SHALL satisfazer o escopo de #75 nesta change: Avaliar DecisionSelfRefineAdvisor e DecisionJudge do projeto comunitário Spring AI Decision Extensions, não do núcleo estável; confirmar API, versão, licença e integração. Comparar resposta única, correção por verificador determinístico e refinamento por avaliador local; usar tarefas delimitadas e fixtures.

#### Scenario: Qualificação de KE-75
- **WHEN** o escopo de #75 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Limite experimental de até duas correções, orçamento cumulativo, timeout, detecção de ausência de progresso, cancelamento, resultados inválidos e falha do avaliador. Medir qualidade independente, tokens totais e latência; aprovação probabilística nunca substitui testes ou autoridade de merge. Nenhuma chamada paga sem autorização. Relacionadas #33 #37 #45 #57 #59 #73.

### Requirement: KE-76 Prompt Engineering Registry e regressão de instruções
O Knowledge Engine SHALL satisfazer o escopo de #76 nesta change: Avaliar PromptTemplate, TemplateRenderer e recursos externos; propor registro versionado em Git para prompts de engenharia, com ID, hash, finalidade, variáveis, modelo/capacidades, contrato de saída, orçamento e política de confiança. Reutilizar skills e normas existentes sem duplicar fonte normativa.

#### Scenario: Qualificação de KE-76
- **WHEN** o escopo de #76 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures de renderização, variáveis ausentes/desconhecidas, escape de conteúdo não confiável, versão e rollback; comparar prompt genérico vs específico em holdout fixado com qualidade/tokens/latência; separar dados de instruções, sem permitir que template amplie escopo ou substitua OpenSpec. Relacionadas #27 #45 #48 #55 #59.

### Requirement: KE-77 Resiliência de inferência e orçamento global de tentativas
O Knowledge Engine SHALL satisfazer o escopo de #77 nesta change: Avaliar retries Spring AI, mecanismos Spring Framework 7 e circuit breaker Spring Cloud como candidatos (confirmar versões). Delimitar deadline, classificação de falhas, retry/backoff, concorrência e fallback lexical autorizado quando embeddings indisponíveis; distinguir falha transitória de negativa de segurança.

#### Scenario: Qualificação de KE-77
- **WHEN** o escopo de #77 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures de indisponibilidade, timeout, 429/5xx, falha permanente, circuit aberto/recuperação, concorrência, cancelamento e retries aninhados; comprovar teto de chamadas e orçamento global, telemetria e fallback sem perda de autorização/procedência. Não repetir efeitos externos desconhecidos; sem fallback remoto pago implícito. Relacionadas #33 #34 #39 #44 #46 #56 #57 #61 #71.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
