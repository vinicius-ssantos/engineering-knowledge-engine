# KE-M7 — Avaliação de Spring AI para inteligência de engenharia

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO. Épico [#26](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/26). Este documento é um inventário e protocolo de avaliação, não uma decisão de adoção nem substituto da change OpenSpec a ser elaborada na #27.

## Contexto e objetivo

O Knowledge Engine recupera documentação e código para consumidores de IA usando Java 21, Spring Boot 4.2.0, Spring AI 2.1.0, Ollama, PostgreSQL/pgvector e fusão lexical/vetorial RRF, conforme README e pom.xml consultados. O README reporta Recall@10 de 92% e p95 de 264 ms. A fonte benchmark/decisao-m5.json atribui 92% à estratégia vetorial, 74% à híbrida e 58% à lexical, com p95 idêntico reportado. São resultados históricos, não reproduzidos na implementação Java atual; ver #80 e [quinta rodada](KE-evolucao-continuada-2026-12-10.md). O objetivo é aumentar a qualidade do contexto, reduzir trabalho repetido e custo de inferência e manter procedência, isolamento e previsibilidade. Avaliar separadamente o Spring AI estável, o Spring AI Agent experimental e extensões comunitárias. Confirmar coordenadas, APIs, versões, licenças, JDK, backend e maturidade em fontes upstream fixadas antes de executar; nenhuma alegação de compatibilidade é qualificação.

## Arquitetura e fronteiras

- Knowledge Engine: recuperação, indexação, memória técnica qualificada, decisões auxiliares e orçamento de contexto. Preservar API e fallback atual; novos componentes opt-in.
- Gateway: autorização e catálogo de ferramentas; busca de ferramentas só após filtro de permissões e com revalidação na invocação.
- WorkflowEngine ou serviço executor existente: scheduling, sessão operacional, checkpoints e adaptadores de agentes. Não duplicar proprietário de continuação.
- AES: padrão normativo, contratos e conformidade; não runtime. MCP Code Runtime e Git Authority Platform preservam suas autoridades de execução e integração. Nenhuma alteração em outros repos faz parte desta avaliação.

Fluxo candidato: identidade autenticada e escopo → consulta original → transformações limitadas (opcionais) → recuperação híbrida por trecho/revisão → junção e reranking (opcionais) → filtros/procedência/limites → contexto. Regras determinísticas antes de modelo local; modelo remoto somente mediante autorização de egress e econômica. Toda decisão probabilística é auxiliar, nunca autorização. O componente experimental deve poder ser desligado sem alterar a baseline.

## Inventário rastreável

Todos os números remetem ao repositório [engineering-knowledge-engine](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues). P0/P1/P2 indicam prioridade proposta, não aprovação técnica. Cada issue tem escopo e critérios próprios; evitar duplicação por meio de experimentos compartilhados.

| Issue | Capacidade | Experimento / disposição esperada |
|---|---|---|
| #27 | OpenSpec e ADRs | Inventário upstream, ameaça, alternativas, rollback |
| #28 | Compatibilidade Agent | Build isolado, versões e smoke offline |
| #29 | Baseline A/B/C | Corpus, ground truth e revisão fixados |
| #30 | Agentes tipados/grafos | Java puro vs framework; zero LLM em fluxo determinístico |
| #31 | RAG adaptativo | Classificação e reformulação limitada; especialistas sem serviços extras |
| #32 | Memória e cache | Procedência, revogação, invalidação, isolamento |
| #33 | Economia | Medir modelos, chamadas, tokens e recursos; FinancialGrant externo |
| #34 | Checkpoints | Crash/replay, efeitos desconhecidos, fencing e reconciliação |
| #35 | MCP/A2A | Contratos e limites entre serviços |
| #36 | Qualificação final | GO/NO-GO por capacidade |
| #37 P0 | Decision Models | Confirmar D1 Omni 600M e comparar regras/modelos; calibração |
| #38 P0 | Reranking/filtro | Precisão de trechos, latência, ataques; filtro não autoritativo |
| #39 P0 | Ranking por chunk | Reproduzir SQL e recuperar trecho relevante/revisão correta |
| #40 P0 | AST Java | Preservar símbolos, linhas e conteúdo; fallback textual |
| #41 P1 | Embeddings pré-calculados | Batching/cache/digest/índices separados |
| #42 P1 | Tool Search | Recall de ferramentas autorizadas, custo total |
| #43 P1 | Session API | Compactação, persistência, serialização e retomada |
| #44 P1 | Micrometer | Telemetria segura e mensurável |
| #45 P1 | Structured Output/evaluators | Schema + verificação semântica independente |
| #46 P0 | Segurança API/cache | Autenticação real, spoofing, revogação e egress |
| #47 P2 | Auto-Dream | Conhecimento candidato, promoção somente com evidência |
| #48 P2 | Agent Skills | Versionamento, fontes confiáveis, sandbox |
| #49 P2 | ACP | Comparar com integração nativa; não pressupor paridade |
| #50 P2 | Modern MCP | Negociação e compatibilidade em fixtures |
| #51 P0 | Jinfer | GGUF/JDK/backend confirmados; execução isolada; Ollama permanece |
| #52 P1 | ONNX | Tokenizador/pooling/normalização; comparação local |
| #53 P0 | Multi-Query | Original + expansão PT-BR/EN limitada; deduplicação |
| #54 P1 | Matryoshka | Dimensões suportadas, qualidade e storage real |
| #55 P0 | Prompt Caching | Cache frio/quente, métricas por provedor, cotas distintas |
| #56 P1 | Abstração de provedores | Contrato de capacidades, fallback autorizado |
| #57 P0 | Tool Call Limits | Limites por turno e globais, loop/cancelamento |
| #58 P1 | Message Parts | Ordem, correlação, estados opacos não portáveis por padrão |
| #59 P1 | Advisors | Ordem, escopo, streaming, exceção, bypass |
| #60 P2 | Multimodal RAG | Originais/hashes/página/região; segurança e relevância |
| #61 P0 | Testcontainers | PostgreSQL/pgvector real, Ollama/doubles, recursos e cleanup |
| #63 P0 | GraphRAG | Relações verificáveis, PostgreSQL primeiro, expansão limitada |
| #64 P0 | Contextual Retrieval | Enriquecimento AST separado do original |
| #65 P1 | Parent-Child Retrieval | Filho preciso e expansão autorizada do pai |
| #66 P0 | Ingestão imutável | Git SHA, manifesto, publicação atômica e rollback |
| #67 P0 | VectorStoreRetriever | Portas e credenciais segregadas |
| #68 P1 | Otimização pgvector | Busca exata, ANN, filtros e planos |
| #69 P1 | Halfvec/quantização | Precisão reduzida, qualidade e storage |
| #70 P1 | Content References | Resolução segura de conteúdo imutável |
| #71 P1 | Lifecycle local | Admissão, fila, keep-alive e recursos |
| #72 P0 | Context Budget/MMR | Tokens, bytes, diversidade e reserva |
| #73 P1 | Decision Guardrails | Defesa complementar e testes adversariais |
| #74 P0 | ToolContext | Identidade confiável separada de argumentos do LLM |
| #75 P1 | DecisionSelfRefineAdvisor | Extensão comunitária, autocorreção limitada |
| #76 P0 | Registro de prompts | Versão, contrato, orçamento e regressão |
| #77 P0 | Resiliência | Deadline e orçamento global de tentativas |
| #78 P0 | Grounded Responses | Evidência verificável e abstention |
| #79 P0 | Ingestão segura | Advisories, limites de parser e isolamento |

## Fundamentação e desenho dos experimentos adicionais

A quarta ampliação está detalhada em [controle operacional, evidências e segurança](KE-M7-controle-operacional.md). Complementa #33/#34/#43/#44/#50/#56/#57/#58/#73, com seis novas issues #74–#79. DecisionGuardrailAdvisor, DecisionSelfRefineAdvisor e DecisionJudge são candidatos do projeto comunitário Spring AI Decision Extensions, não APIs garantidas do núcleo.

A terceira ampliação está detalhada em [recuperação estrutural, integridade e escalabilidade](KE-M7-recuperacao-estrutural.md), incluindo hipóteses de inspeção estática, arquitetura, 11 experimentos, dependências e critérios. Priorizar #66/#67/#39 e distinguir extensões próprias de APIs nativas.

### Inferência local (#51, #52, #54, #56)

Comparar Ollama (baseline, processo externo), Jinfer (integração comunitária candidata, GGUF, execução no processo JVM quando suportada) e ONNX/TransformersEmbeddingModel. Para cada combinação registrar artefato/hash, quantização, JDK, tokenizer, pooling, normalização, modelo/dimensão, CPU/GPU, heap e memória nativa. Não misturar vetores de diferentes espaços sem comprovar compatibilidade. A máquina de referência tem 32 GB RAM e RTX 4060 Ti 8 GB; disponibilidade efetiva deve ser medida antes de cada execução. Medir latência fria/quente, throughput, RAM/VRAM, startup e recuperação de falhas. Separar efeito da troca do runtime do efeito de modelo/quantização. A alternativa dentro da JVM pode aumentar impacto de falha; testar em processo descartável. Matryoshka: experimentar 128/256/512/1024 apenas se o modelo suporta a redução; bytes teóricos float32 = 4 × dimensão × quantidade, mas medir índice e overhead reais. Não criar novo gateway de inferência sem lacuna demonstrada. API comercial e assinatura não são equivalentes; nenhum fallback pago automático.

### Recuperação e contexto (#39, #40, #53, #55, #60)

Inspeção anterior do código em main indicou seleção do primeiro chunk por caminho, score final 0.0, FTS sem ordenação explícita, combinação DISTINCT/distância vetorial e ausência de filtro explícito de SHA na busca; ChunkadorTexto usa 1400 caracteres e pode truncar linhas longas. Confirmar no SHA de execução, reproduzir no banco real, não afirmar impacto antes do teste. Comparar chunking atual, por token e AST com preservação de linhas e símbolos. Avaliar RewriteQueryTransformer, CompressionQueryTransformer, TranslationQueryTransformer, MultiQueryExpander, DocumentJoiner e RetrievalAugmentationAdvisor após confirmar APIs. Preservar consulta original, escopo e revisão; limites de fan-out, timeout e deduplicação por procedência; medir custo de geração adicional.

Separar cache de embedding, recuperação, semântico, sessão e prompt. Prefixos estáveis versionados podem favorecer caching nativo quando suportado pelo provedor. Medir leituras/escritas, tokens totais e cacheados, latência e custo real autorizado, sem inferir desconto de cotas do ChatGPT/Codex. Revogação e mudança de SHA invalidam resultados conforme política. Multimodal: avaliar PDF/diagrama/captura com metadados de página e região, originais imutáveis e hashes; descrição gerada não substitui evidência original; corpus autorizado e sanitizado.

### Controle de execução e interoperabilidade (#57, #58, #59)

Verificar limites de chamadas nativos por turno e complementá-los com limites globais de tarefa, sessão, risco, custo e tempo. A autorização do Gateway é independente; falha ou fallback não amplia resolução de ferramentas. Testar loops, concorrência, cancelamento e efeitos desconhecidos; não repetir efeito externo sem reconciliação. Avaliar representações de partes de mensagem (texto, ferramentas, mídia, metadados opacos quando fornecidos) e motivos de término; preservar ordem e correlação, não coletar raciocínio privado nem presumir portabilidade de sessão entre provedores. Advisors: instrumentar ordem, streaming, exceções, retries e redaction; não colocar política mandatória exclusivamente em interceptor contornável.

### Infraestrutura (#61)

Fixar digests das imagens, modelo e versão do corpus. Suite offline com doubles deve continuar independente de serviços externos; suite real opt-in usa PostgreSQL/pgvector e Ollama quando recursos admitidos. Testar consultas, versionamento, concorrência, isolamento, timeouts e falhas. Sem rede externa por padrão durante execução; aquisição de artefatos é etapa explícita. Limites de recursos, teardown e evidências do CI no SHA efetivo. Não marcar PASS por ausência de infraestrutura.

## Protocolo comum de qualificação

A quinta rodada propõe trilhas KE-M8–KE-M10 em separado; #80 é pré-condição de GO de adoção por evidência atual e #81 acompanha versões. Ver [documento](KE-evolucao-continuada-2026-12-10.md). A KE-M7 permanece com 52 issues técnicas.

1. #27 formaliza OpenSpec e ADRs; #29 congela baseline original A antes de qualquer alteração. #28, #46 e #61 podem avançar cedo, respeitando dependências. #44 instrumenta antes das medições.
2. #39/#40 corrigem e medem separadamente; preservar baseline corrigida A'. #37 e #51/#52 podem ser experimentos paralelos após confirmação de compatibilidade e recursos.
3. Comparar B (adaptativo Java convencional, sobre A') e C (adaptativo com Spring AI Agent, sobre mesma A'). Isolar contribuição de cada API do Spring AI, incluindo #38/#53 e #55; ablações quando viáveis.
4. Medir Recall@10 por arquivo e por trecho separadamente, MRR, nDCG, p50/p95, chamadas, tokens totais/cacheados, RAM/VRAM, armazenamento, tempo de ingestão e qualidade de tarefa. Fixar consultas holdout, modelo, SHA, configuração e ambiente; registrar repetição e variabilidade. Não usar holdout para ajustar limiares.
5. Metas candidatas: Recall@10 não inferior à baseline comparável (referência histórica vetorial 92%, híbrida 74%; reproduzir antes de usar como baseline); qualidade não inferior; redução de 25% tokens e 30% chamadas remotas somente se medidas em tarefas equivalentes; p95 com limiar definido antes do ensaio; zero violações de isolamento, vazamentos e duplicação de efeitos nas fixtures negativas. Ausência de dados = NÃO TESTADO/BLOQUEADO, não PASS.
6. #36 consolida cada uma das demais issues #27–#61 e #63–#79 (a #62 é PR) e decide GO/NO-GO/ADIAR com justificativa, evidências ligadas ao SHA, rollback e fronteiras. NO-GO fundamentado é resultado válido. P2 não exige implementação se falta valor demonstrável.

## Segurança e não objetivos

Identidade, escopo e classificação normativa no corpo de requisição não devem ser tratados como autoridade sem verificar a fronteira autenticada (#46). Testar acesso direto, escopo/identidade forjados, revogação, cache poisoning, prompt injection, egress por destino/tokens e logs sanitizados. Validar advisories e versões em fonte oficial antes de inferir exposição. Conteúdo recuperado e memória gerada são dados não confiáveis; preservar distinção de evidência normativa. Checkpoint não implica exactly-once; efeitos externos requerem autorização, idempotência, fencing e reconciliação no serviço dono. Não incluir produção, migração de banco obrigatória, endpoints públicos novos, mudanças em outros repos, chamadas pagas não autorizadas ou gates humanos obrigatórios. Manter gates técnicos existentes.

## Referências de partida (a verificar e fixar na #27)

- https://docs.spring.io/spring-ai/reference/
- https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
- https://docs.spring.io/spring-ai/reference/api/embeddings.html
- https://github.com/spring-projects/spring-ai
- https://github.com/spring-projects-experimental/spring-ai-agent
- https://github.com/spring-ai-community/spring-ai-agent-utils
- https://github.com/spring-ai-community/spring-ai-acp-harness-client
- README.md, pom.xml, docs/ROADMAP.md e src/main/java/br/com/vinicius/knowledge/.
- ADR 0001 e experimentos de goal-control do Agentic Engineering Standard.

Não foram executados benchmarks ou protótipos para este documento. O épico #26 contém o checklist das 52 issues técnicas e as dependências; a associação ao objeto milestone nativo depende da disponibilidade da API.
