# Fechamento do KE v1 como experimental

## Decisão

O v1 fica como serviço **local e experimental**. A adoção está **ADIADA**: no único teste com um agente real, a tool não trouxe ganho ([plano e resultados](PLANO-INTEGRACAO-GATEWAY.md)). Nada vai para o Gateway compartilhado nem para produção.

## O que funciona

| Capacidade | Evidência |
|---|---|
| Recuperação lexical, vetorial e híbrida com escopo, revogação e snapshot imutável | [operação](OPERACAO-KE-M11.md), [autorização](AUTORIZACAO-KE-M11.md) |
| Pacote de contexto por tarefa, desligado por padrão | [contexto por tarefa](TAREFA-CONTEXTO-M12.md) |
| Tool MCP `get_task_context`, desligada por padrão | [plano, fases 1 e 2](PLANO-INTEGRACAO-GATEWAY.md) |

## Limites conhecidos

- Indexação: até 100 arquivos, 512 KiB e 512 trechos; um repositório e um commit por concessão; `.ps1`, `.sql` e `.properties` não entram.
- O Gateway bloqueia a tool no caminho dinâmico com a proteção de conteúdo ligada.
- O KE não recebe a identidade do usuário final.
- O filtro de segredos é por padrões e não prova ausência de segredos.
- Medições com corpus pequeno; carga medida só em rajada curta, cerca de 5 consultas por segundo.
- As mudanças OpenSpec não qualificadas continuam como propostas, sem arquivamento.

## Ensaio na VPS

Em 2026-12-24, o commit `28e7b5d` rodou de ponta a ponta na VPS (KVM 4, sem GPU, Ubuntu 24.04), em contêineres Docker próprios, fora do k3s, sem portas publicadas, com o modelo limitado a 3 CPUs. Ensaio único, roteiro temporário não versionado.

| Medida | Resultado |
|---|---|
| Build sem testes | 20 s |
| Indexação de 407 trechos | 483 s (inclui a inicialização da JVM) |
| Reindexação sem mudança | 6 s |
| Consulta lexical, vetorial e híbrida (mediana de 6) | 66, 231 e 209 ms (máximo 759 ms) |
| Pacote de contexto via MCP (18 chamadas) | mediana 262 ms, máximo 348 ms |
| Memória após o uso | modelo 1,05 GiB; serviço 197 MiB; banco 34 MiB |
| Sem credencial e após revogação | 403 |

Nas 18 chamadas, 9 vieram `COMPLETE` e 9 `INSUFFICIENT_EVIDENCE` (alguma categoria obrigatória sem evidência, em 20 mil bytes). Não foram testados: Gateway, agente, backup e restauração, carga, concorrência e operação contínua. Contêineres, rede, imagens, código e credenciais do ensaio foram removidos.

## Uso na VPS e nova medição (2026-12-25)

Depois do fechamento, o KE passou a rodar no k3s da VPS com três índices (este repositório, o `personal-platform-infra` e um mapa gerado das fichas), e um agente no PC do operador consulta por uma ferramenta MCP local (SSH).

### Agente com e sem o KE

Seis perguntas e o gabarito automático foram fixados antes da execução (`scripts/avaliar-agente-ke.py` no `personal-platform-infra`, commit `49edb85`). Os dois lados tinham leitura de um clone do infra em `d72fb3f`; um deles tinha também a ferramenta KE. Modelo `sonnet` do Claude Code 2.1.140, uma execução por pergunta e lado.

| Medida | Sem KE | Com KE |
|---|---|---|
| Acertos pelo gabarito | 5/6 | 4/6 |
| Chamadas de ferramenta | 28 | 12 |
| Tokens (com cache) | 616768 | 343493 |
| Tempo total | 111 s | 76 s |

Leitura: **não houve ganho de qualidade**, e a adoção continua **ADIADA**. O agente usou o KE em só 2 das 6 perguntas; nas outras quatro a diferença entre os lados é variação da execução. Nessas 2 houve menos descoberta (20 chamadas sem KE, 5 com), o que é um indício e não uma conclusão. O gabarito é frágil: na pergunta 2 (ambígua) os dois lados erraram, e na pergunta 4 o acerto sem KE parece falso positivo, pois a resposta diz não ter encontrado o limite.

### Restauração do banco

Um `pg_dump` novo do banco `ke` da VPS foi restaurado num contêiner descartável, sem rede, com a mesma imagem do PostgreSQL: 4 gerações e 695 trechos com resumos MD5 idênticos aos da origem. O ensaio não exercitou o backup cifrado no R2, que depende da chave privada.

### Revogação e carga no k3s

Executado com `scripts/qualificar-vps-ke.py` do `personal-platform-infra` (commit `a13af68`).

- Revogação: a concessão do mapa respondeu 200, depois 403 quando revogada (outro índice seguiu 200) e 200 depois de restaurada. Cada troca reinicia o KE.
- Carga: 60 consultas híbridas por nível, todas 200, sem reinício de contêiner durante a carga.

| Consultas paralelas | Mediana | p95 | Máximo | Tempo das 60 |
|---|---|---|---|---|
| 1 | 210 ms | 248 ms | 316 ms | 12,7 s |
| 4 | 841 ms | 986 ms | 1083 ms | 12,4 s |
| 8 | 1786 ms | 1988 ms | 2116 ms | 12,7 s |

A vazão fica em cerca de 5 consultas por segundo nos três níveis: paralelismo só aumenta a espera. É uma rajada curta pelo port-forward, não um teste de operação contínua.

## Quando retomar

Retomar quando houver um caso real em que a busca textual não baste, como um repositório grande ou vários repositórios. A #95 (consumidor) e a #102 (qualificação em tarefas reais) ficam abertas para isso. O primeiro passo seria ampliar os limites de indexação e repetir a fase 3 com perguntas que não saturem.

## Destino das issues

Nenhuma issue foi fechada. As que ficam fora do v1 receberam a etiqueta [`pos-v1`](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues?q=is%3Aissue+is%3Aopen+label%3Apos-v1): não implementar por enquanto. Parte de #97 a #101 foi entregue, sem cumprir todos os critérios de aceite. Sem etiqueta ficam #95 e #102 (o que falta para retomar) e a #93 (concluída só na fronteira local; a identidade atestada pelo Gateway passou para a #95).

### M0 a M6: fundação, protótipo e descoberta

- [#1](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/1) KE-M0: Qualificar fundação e pesquisa: `pos-v1`
- [#2](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/2) KE-M1: Protótipo de recuperação local: `pos-v1`
- [#3](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/3) KE-M2: Recuperação híbrida versionada: `pos-v1`
- [#4](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/4) KE-M3: API de contexto e qualificação de segurança: `pos-v1`
- [#5](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/5) KE-M4: Integração MCP opt-in: `pos-v1`
- [#6](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/6) KE-M5: Medir ganhos e decidir GO/NO-GO: `pos-v1`
- [#7](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/7) KE-M6: Descoberta de inteligência multirrepositório: `pos-v1`

### M7: pesquisa sobre Spring AI e técnicas

- [#26](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/26) KE-M7: Avaliar Spring AI e Spring AI Agent para inteligência de engenharia (épico): `pos-v1`
- [#27](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/27) KE-M7-01: OpenSpec, ADRs e inventário de capacidades: `pos-v1`
- [#28](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/28) KE-M7-02: Laboratório de compatibilidade Spring AI Agent: `pos-v1`
- [#29](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/29) KE-M7-03: Baseline e protocolo de benchmark A/B/C: `pos-v1`
- [#30](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/30) KE-M7-04: Agentes tipados e grafos determinísticos: `pos-v1`
- [#31](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/31) KE-M7-05: RAG adaptativo e especialistas de conhecimento: `pos-v1`
- [#32](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/32) KE-M7-06: Memória de engenharia e cache com procedência: `pos-v1`
- [#33](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/33) KE-M7-07: Economia, seleção de modelos e limites de recursos: `pos-v1`
- [#34](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/34) KE-M7-08: Checkpointing e execução durável: limites e recuperação: `pos-v1`
- [#35](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/35) KE-M7-09: Interoperabilidade MCP/A2A e fronteiras de orquestração: `pos-v1`
- [#36](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/36) KE-M7-10: Segurança, regressão e decisão automatizada GO/NO-GO: `pos-v1`
- [#37](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/37) KE-M7-11: Decision Models locais — D1 Omni 600M: `pos-v1`
- [#38](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/38) KE-M7-12: Document Reranking e filtragem inteligente: `pos-v1`
- [#39](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/39) KE-M7-13: Recuperação por chunk e correção do ranking atual: `pos-v1`
- [#40](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/40) KE-M7-14: Chunking semântico baseado em AST Java: `pos-v1`
- [#41](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/41) KE-M7-15: Pre-computed Embeddings e indexação em lotes: `pos-v1`
- [#42](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/42) KE-M7-16: Tool Search e integração conceitual com Gateway: `pos-v1`
- [#43](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/43) KE-M7-17: Session API e compactação de contexto: `pos-v1`
- [#44](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/44) KE-M7-18: Observabilidade com Micrometer: `pos-v1`
- [#45](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/45) KE-M7-19: Structured Output e Decision Evaluators: `pos-v1`
- [#46](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/46) KE-M7-20: Segurança e isolamento de memória/cache e API: `pos-v1`
- [#47](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/47) KE-M7-21: Auto-Dream e consolidação de conhecimento: `pos-v1`
- [#48](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/48) KE-M7-22: Agent Skills e carregamento sob demanda: `pos-v1`
- [#49](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/49) KE-M7-23: ACP Harness Client: `pos-v1`
- [#50](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/50) KE-M7-24: Compatibilidade com Modern MCP: `pos-v1`
- [#51](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/51) KE-M7-25: Jinfer — inferência local dentro da JVM: `pos-v1`
- [#52](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/52) KE-M7-26: ONNX Runtime e embeddings locais: `pos-v1`
- [#53](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/53) KE-M7-27: Multi-Query e Query Transformers: `pos-v1`
- [#54](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/54) KE-M7-28: Matryoshka Embeddings e redução dimensional: `pos-v1`
- [#55](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/55) KE-M7-29: Prompt Caching e economia por prefixos: `pos-v1`
- [#56](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/56) KE-M7-30: Abstração de provedores e Model Gateway: `pos-v1`
- [#57](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/57) KE-M7-31: Tool Call Limits e controle de execução: `pos-v1`
- [#58](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/58) KE-M7-32: Message Parts e interoperabilidade de sessões: `pos-v1`
- [#59](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/59) KE-M7-33: Advisors API e políticas transversais: `pos-v1`
- [#60](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/60) KE-M7-34: Multimodal RAG para evidências e diagramas: `pos-v1`
- [#61](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/61) KE-M7-35: Testcontainers e testes reais de integração: `pos-v1`
- [#63](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/63) KE-M7-36: GraphRAG e grafo de dependências de engenharia: `pos-v1`
- [#64](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/64) KE-M7-37: Contextual Retrieval e enriquecimento estrutural: `pos-v1`
- [#65](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/65) KE-M7-38: Parent-Child Retrieval para código e documentação: `pos-v1`
- [#66](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/66) KE-M7-39: Ingestão imutável e integridade de snapshots Git SHA: `pos-v1`
- [#67](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/67) KE-M7-40: VectorStoreRetriever e segregação de permissões: `pos-v1`
- [#68](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/68) KE-M7-41: Otimização HNSW, IVFFlat e pgvector: `pos-v1`
- [#69](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/69) KE-M7-42: Halfvec e quantização vetorial: `pos-v1`
- [#70](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/70) KE-M7-43: Document Content References e resolução de conteúdo: `pos-v1`
- [#71](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/71) KE-M7-44: Lifecycle e admissão de modelos locais: `pos-v1`
- [#72](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/72) KE-M7-45: Context Budget Engine e diversidade MMR: `pos-v1`
- [#73](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/73) KE-M7-46: Decision Guardrails para entradas e respostas: `pos-v1`
- [#74](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/74) KE-M7-47: ToolContext e identidade autenticada nas ferramentas: `pos-v1`
- [#75](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/75) KE-M7-48: DecisionSelfRefineAdvisor e autocorreção limitada: `pos-v1`
- [#76](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/76) KE-M7-49: Prompt Engineering Registry e regressão de instruções: `pos-v1`
- [#77](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/77) KE-M7-50: Resiliência de inferência e orçamento global de tentativas: `pos-v1`
- [#78](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/78) KE-M7-51: Grounded Responses e contratos de evidência: `pos-v1`
- [#79](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/79) KE-M7-52: Ingestão segura de documentos e limites de processamento: `pos-v1`

### M8 a M10: plataforma e recuperação avançada

- [#80](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/80) KE-M8-01: Reconciliar baseline, evidências e gate de qualificação Java: `pos-v1`
- [#81](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/81) KE-M8-02: Qualificação contínua de versões e contratos Spring AI: `pos-v1`
- [#82](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/82) KE-M9-01: Spring Batch 6.1 para ingestão reiniciável e gerações atômicas: `pos-v1`
- [#83](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/83) KE-M9-02: Eventos transacionais de conhecimento e invalidação confiável: `pos-v1`
- [#84](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/84) KE-M10-01: Arquitetura modular verificável com Spring Modulith: `pos-v1`
- [#85](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/85) KE-M10-02: OpenRewrite LST e análise semântica tipada de código Java: `pos-v1`
- [#86](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/86) KE-M9-03: Recuperação temporal e histórico verificável de conhecimento: `pos-v1`
- [#87](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/87) KE-M8-03: Benchmark de produtividade real dos agentes com e sem Knowledge Engine: `pos-v1`
- [#88](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/88) KE-M10-03: Recuperação lexical especializada em código — FTS e Apache Lucene: `pos-v1`
- [#89](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/89) KE-M10-04: Late Interaction e recuperação sparse/multivetorial especializada: `pos-v1`
- [#90](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/90) KE-M10-05: Learning to Rank e ranking de engenharia baseado em feedback: `pos-v1`

### M11: piloto

- [#93](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/93) KE-M11-03: Entregar fronteira de autorização, snapshot e egress confiáveis: sem etiqueta
- [#95](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/95) KE-M11-05: Integrar primeiro consumidor real via Repo Research/AES: sem etiqueta
- [#96](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/96) KE-M11-06: Qualificar baseline Java e piloto operacional: `pos-v1`

### M12: contexto por tarefa

- [#97](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/97) KE-M12-01: Definir Task Context Contract e taxonomia de tarefas: `pos-v1`
- [#98](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/98) KE-M12-02: Implementar planejamento determinístico de recuperação por tarefa: `pos-v1`
- [#99](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/99) KE-M12-03: Implementar montagem de pacote de contexto com evidências: `pos-v1`
- [#100](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/100) KE-M12-04: Implementar orçamento de contexto, seleção e compressão segura: `pos-v1`
- [#101](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/101) KE-M12-05: Expor operação prepare_task_context e integrar bundle ao agente: `pos-v1`
- [#102](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/102) KE-M12-06: Qualificar Context Compiler em tarefas reais: sem etiqueta

### M13: sincronização

- [#103](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/103) KE-M13-01: Registro de fontes e política de sincronização autorizada: `pos-v1`
- [#104](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/104) KE-M13-02: Implementar ingestão incremental Git e reutilização de embeddings: `pos-v1`
- [#105](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/105) KE-M13-03: Implementar eventos, fila durável, reconciliação e publicação atômica: `pos-v1`
- [#106](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/106) KE-M13-04: Entregar frescor, histórico as-of e invalidação de conhecimento: `pos-v1`
- [#107](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/107) KE-M13-05: Qualificar sincronização contínua em repositórios piloto: `pos-v1`

### M14: grafo de engenharia

- [#108](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/108) KE-M14-01: Definir modelo de grafo e proveniência multirrepositório: `pos-v1`
- [#109](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/109) KE-M14-02: Implementar extração de símbolos e dependências de código: `pos-v1`
- [#110](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/110) KE-M14-03: Implementar inteligência de contratos e consumidores: `pos-v1`
- [#111](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/111) KE-M14-04: Relacionar requisitos, ADRs, OpenSpec e testes a implementações: `pos-v1`
- [#112](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/112) KE-M14-05: Integrar GraphRAG e inteligência arquitetural ao Context Compiler: `pos-v1`

### M15: impacto e testes

- [#113](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/113) KE-M15-01: Implementar Semantic Change Set por revisão e PR: `pos-v1`
- [#114](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/114) KE-M15-02: Implementar análise de impacto multirrepositório e compatibilidade: `pos-v1`
- [#115](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/115) KE-M15-03: Implementar Test Intelligence e seleção conservadora de testes: `pos-v1`
- [#116](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/116) KE-M15-04: Entregar relatório de impacto e risco arquitetural para agentes: `pos-v1`

### M16: memória de experiência

- [#117](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/117) KE-M16-01: Definir contrato interoperável de experiência de engenharia: `pos-v1`
- [#118](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/118) KE-M16-02: Implementar captura de experiências verificadas pós-tarefa: `pos-v1`
- [#119](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/119) KE-M16-03: Implementar consolidação, contradições e expiração de experiências: `pos-v1`
- [#120](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/120) KE-M16-04: Integrar recuperação de experiências ao Context Compiler: `pos-v1`
- [#121](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/121) KE-M16-05: Qualificar memória compartilhada entre consumidores independentes: `pos-v1`

### M17: maturidade e adoção

- [#122](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/122) KE-M17-01: Definir matriz de adoção e rollout multirrepositório: `pos-v1`
- [#123](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/123) KE-M17-02: Implementar otimizações econômicas selecionadas por evidência: `pos-v1`
- [#124](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/124) KE-M17-03: Qualificar escalabilidade, resiliência e operação contínua: `pos-v1`
- [#125](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/125) KE-M17-04: Executar benchmark estratégico independente de produtividade: `pos-v1`
- [#126](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/126) KE-M17-05: Gate de maturidade 9,5, release qualificada e plano de evolução: `pos-v1`
- [#127](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/127) Programa estratégico KE-M11–KE-M17: alcançar maturidade 9,5/10 (épico): `pos-v1`

### M18: inteligência assistida

- [#130](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/130) KE-M18-01: Contrato de análise especializada e fronteiras com Agent Runtime: `pos-v1`
- [#131](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/131) KE-M18-02: Qualificar adaptadores Codex SDK, App Server e Claude Agent SDK: `pos-v1`
- [#132](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/132) KE-M18-03: Adaptive Knowledge Intelligence e admissão econômica: `pos-v1`
- [#133](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/133) KE-M18-04: Deep Repository Analysis, enriquecimento e validação de conhecimento: `pos-v1`
- [#134](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/134) KE-M18-05: Qualificar benefício, interoperabilidade e custo da inteligência assistida: `pos-v1`
