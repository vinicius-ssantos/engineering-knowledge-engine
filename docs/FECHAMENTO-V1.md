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
- Medições com um cliente e corpus pequeno; sem teste de carga.
- As mudanças OpenSpec não qualificadas continuam como propostas, sem arquivamento.

## Quando retomar

Retomar quando houver um caso real em que a busca textual não baste, como um repositório grande ou vários repositórios. A #95 (consumidor) e a #102 (qualificação em tarefas reais) ficam abertas para isso. O primeiro passo seria ampliar os limites de indexação e repetir a fase 3 com perguntas que não saturem.

## Destino das issues

"Não planejada" significa fora do escopo do v1, não descartada: a issue pode ser reaberta. Parte do trabalho de #97 a #101 foi entregue, mas sem cumprir todos os critérios de aceite. A #93 é concluída só para a fronteira local; a identidade atestada pelo Gateway passou para a #95.

### M0 a M6: fundação, protótipo e descoberta

- [#1](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/1) KE-M0: Qualificar fundação e pesquisa: **fechar como não planejada**
- [#2](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/2) KE-M1: Protótipo de recuperação local: **fechar como não planejada**
- [#3](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/3) KE-M2: Recuperação híbrida versionada: **fechar como não planejada**
- [#4](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/4) KE-M3: API de contexto e qualificação de segurança: **fechar como não planejada**
- [#5](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/5) KE-M4: Integração MCP opt-in: **fechar como não planejada**
- [#6](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/6) KE-M5: Medir ganhos e decidir GO/NO-GO: **fechar como não planejada**
- [#7](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/7) KE-M6: Descoberta de inteligência multirrepositório: **fechar como não planejada**

### M7: pesquisa sobre Spring AI e técnicas

- [#26](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/26) KE-M7: Avaliar Spring AI e Spring AI Agent para inteligência de engenharia (épico): **fechar como não planejada**
- [#27](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/27) KE-M7-01: OpenSpec, ADRs e inventário de capacidades: **fechar como não planejada**
- [#28](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/28) KE-M7-02: Laboratório de compatibilidade Spring AI Agent: **fechar como não planejada**
- [#29](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/29) KE-M7-03: Baseline e protocolo de benchmark A/B/C: **fechar como não planejada**
- [#30](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/30) KE-M7-04: Agentes tipados e grafos determinísticos: **fechar como não planejada**
- [#31](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/31) KE-M7-05: RAG adaptativo e especialistas de conhecimento: **fechar como não planejada**
- [#32](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/32) KE-M7-06: Memória de engenharia e cache com procedência: **fechar como não planejada**
- [#33](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/33) KE-M7-07: Economia, seleção de modelos e limites de recursos: **fechar como não planejada**
- [#34](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/34) KE-M7-08: Checkpointing e execução durável: limites e recuperação: **fechar como não planejada**
- [#35](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/35) KE-M7-09: Interoperabilidade MCP/A2A e fronteiras de orquestração: **fechar como não planejada**
- [#36](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/36) KE-M7-10: Segurança, regressão e decisão automatizada GO/NO-GO: **fechar como não planejada**
- [#37](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/37) KE-M7-11: Decision Models locais — D1 Omni 600M: **fechar como não planejada**
- [#38](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/38) KE-M7-12: Document Reranking e filtragem inteligente: **fechar como não planejada**
- [#39](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/39) KE-M7-13: Recuperação por chunk e correção do ranking atual: **fechar como não planejada**
- [#40](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/40) KE-M7-14: Chunking semântico baseado em AST Java: **fechar como não planejada**
- [#41](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/41) KE-M7-15: Pre-computed Embeddings e indexação em lotes: **fechar como não planejada**
- [#42](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/42) KE-M7-16: Tool Search e integração conceitual com Gateway: **fechar como não planejada**
- [#43](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/43) KE-M7-17: Session API e compactação de contexto: **fechar como não planejada**
- [#44](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/44) KE-M7-18: Observabilidade com Micrometer: **fechar como não planejada**
- [#45](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/45) KE-M7-19: Structured Output e Decision Evaluators: **fechar como não planejada**
- [#46](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/46) KE-M7-20: Segurança e isolamento de memória/cache e API: **fechar como não planejada**
- [#47](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/47) KE-M7-21: Auto-Dream e consolidação de conhecimento: **fechar como não planejada**
- [#48](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/48) KE-M7-22: Agent Skills e carregamento sob demanda: **fechar como não planejada**
- [#49](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/49) KE-M7-23: ACP Harness Client: **fechar como não planejada**
- [#50](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/50) KE-M7-24: Compatibilidade com Modern MCP: **fechar como não planejada**
- [#51](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/51) KE-M7-25: Jinfer — inferência local dentro da JVM: **fechar como não planejada**
- [#52](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/52) KE-M7-26: ONNX Runtime e embeddings locais: **fechar como não planejada**
- [#53](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/53) KE-M7-27: Multi-Query e Query Transformers: **fechar como não planejada**
- [#54](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/54) KE-M7-28: Matryoshka Embeddings e redução dimensional: **fechar como não planejada**
- [#55](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/55) KE-M7-29: Prompt Caching e economia por prefixos: **fechar como não planejada**
- [#56](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/56) KE-M7-30: Abstração de provedores e Model Gateway: **fechar como não planejada**
- [#57](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/57) KE-M7-31: Tool Call Limits e controle de execução: **fechar como não planejada**
- [#58](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/58) KE-M7-32: Message Parts e interoperabilidade de sessões: **fechar como não planejada**
- [#59](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/59) KE-M7-33: Advisors API e políticas transversais: **fechar como não planejada**
- [#60](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/60) KE-M7-34: Multimodal RAG para evidências e diagramas: **fechar como não planejada**
- [#61](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/61) KE-M7-35: Testcontainers e testes reais de integração: **fechar como não planejada**
- [#63](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/63) KE-M7-36: GraphRAG e grafo de dependências de engenharia: **fechar como não planejada**
- [#64](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/64) KE-M7-37: Contextual Retrieval e enriquecimento estrutural: **fechar como não planejada**
- [#65](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/65) KE-M7-38: Parent-Child Retrieval para código e documentação: **fechar como não planejada**
- [#66](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/66) KE-M7-39: Ingestão imutável e integridade de snapshots Git SHA: **fechar como não planejada**
- [#67](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/67) KE-M7-40: VectorStoreRetriever e segregação de permissões: **fechar como não planejada**
- [#68](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/68) KE-M7-41: Otimização HNSW, IVFFlat e pgvector: **fechar como não planejada**
- [#69](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/69) KE-M7-42: Halfvec e quantização vetorial: **fechar como não planejada**
- [#70](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/70) KE-M7-43: Document Content References e resolução de conteúdo: **fechar como não planejada**
- [#71](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/71) KE-M7-44: Lifecycle e admissão de modelos locais: **fechar como não planejada**
- [#72](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/72) KE-M7-45: Context Budget Engine e diversidade MMR: **fechar como não planejada**
- [#73](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/73) KE-M7-46: Decision Guardrails para entradas e respostas: **fechar como não planejada**
- [#74](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/74) KE-M7-47: ToolContext e identidade autenticada nas ferramentas: **fechar como não planejada**
- [#75](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/75) KE-M7-48: DecisionSelfRefineAdvisor e autocorreção limitada: **fechar como não planejada**
- [#76](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/76) KE-M7-49: Prompt Engineering Registry e regressão de instruções: **fechar como não planejada**
- [#77](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/77) KE-M7-50: Resiliência de inferência e orçamento global de tentativas: **fechar como não planejada**
- [#78](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/78) KE-M7-51: Grounded Responses e contratos de evidência: **fechar como não planejada**
- [#79](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/79) KE-M7-52: Ingestão segura de documentos e limites de processamento: **fechar como não planejada**

### M8 a M10: plataforma e recuperação avançada

- [#80](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/80) KE-M8-01: Reconciliar baseline, evidências e gate de qualificação Java: **fechar como não planejada**
- [#81](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/81) KE-M8-02: Qualificação contínua de versões e contratos Spring AI: **fechar como não planejada**
- [#82](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/82) KE-M9-01: Spring Batch 6.1 para ingestão reiniciável e gerações atômicas: **fechar como não planejada**
- [#83](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/83) KE-M9-02: Eventos transacionais de conhecimento e invalidação confiável: **fechar como não planejada**
- [#84](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/84) KE-M10-01: Arquitetura modular verificável com Spring Modulith: **fechar como não planejada**
- [#85](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/85) KE-M10-02: OpenRewrite LST e análise semântica tipada de código Java: **fechar como não planejada**
- [#86](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/86) KE-M9-03: Recuperação temporal e histórico verificável de conhecimento: **fechar como não planejada**
- [#87](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/87) KE-M8-03: Benchmark de produtividade real dos agentes com e sem Knowledge Engine: **fechar como não planejada**
- [#88](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/88) KE-M10-03: Recuperação lexical especializada em código — FTS e Apache Lucene: **fechar como não planejada**
- [#89](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/89) KE-M10-04: Late Interaction e recuperação sparse/multivetorial especializada: **fechar como não planejada**
- [#90](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/90) KE-M10-05: Learning to Rank e ranking de engenharia baseado em feedback: **fechar como não planejada**

### M11: piloto

- [#93](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/93) KE-M11-03: Entregar fronteira de autorização, snapshot e egress confiáveis: **fechar como concluída**
- [#95](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/95) KE-M11-05: Integrar primeiro consumidor real via Repo Research/AES: **manter aberta**
- [#96](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/96) KE-M11-06: Qualificar baseline Java e piloto operacional: **fechar como não planejada**

### M12: contexto por tarefa

- [#97](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/97) KE-M12-01: Definir Task Context Contract e taxonomia de tarefas: **fechar como não planejada**
- [#98](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/98) KE-M12-02: Implementar planejamento determinístico de recuperação por tarefa: **fechar como não planejada**
- [#99](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/99) KE-M12-03: Implementar montagem de pacote de contexto com evidências: **fechar como não planejada**
- [#100](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/100) KE-M12-04: Implementar orçamento de contexto, seleção e compressão segura: **fechar como não planejada**
- [#101](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/101) KE-M12-05: Expor operação prepare_task_context e integrar bundle ao agente: **fechar como não planejada**
- [#102](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/102) KE-M12-06: Qualificar Context Compiler em tarefas reais: **manter aberta**

### M13: sincronização

- [#103](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/103) KE-M13-01: Registro de fontes e política de sincronização autorizada: **fechar como não planejada**
- [#104](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/104) KE-M13-02: Implementar ingestão incremental Git e reutilização de embeddings: **fechar como não planejada**
- [#105](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/105) KE-M13-03: Implementar eventos, fila durável, reconciliação e publicação atômica: **fechar como não planejada**
- [#106](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/106) KE-M13-04: Entregar frescor, histórico as-of e invalidação de conhecimento: **fechar como não planejada**
- [#107](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/107) KE-M13-05: Qualificar sincronização contínua em repositórios piloto: **fechar como não planejada**

### M14: grafo de engenharia

- [#108](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/108) KE-M14-01: Definir modelo de grafo e proveniência multirrepositório: **fechar como não planejada**
- [#109](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/109) KE-M14-02: Implementar extração de símbolos e dependências de código: **fechar como não planejada**
- [#110](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/110) KE-M14-03: Implementar inteligência de contratos e consumidores: **fechar como não planejada**
- [#111](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/111) KE-M14-04: Relacionar requisitos, ADRs, OpenSpec e testes a implementações: **fechar como não planejada**
- [#112](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/112) KE-M14-05: Integrar GraphRAG e inteligência arquitetural ao Context Compiler: **fechar como não planejada**

### M15: impacto e testes

- [#113](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/113) KE-M15-01: Implementar Semantic Change Set por revisão e PR: **fechar como não planejada**
- [#114](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/114) KE-M15-02: Implementar análise de impacto multirrepositório e compatibilidade: **fechar como não planejada**
- [#115](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/115) KE-M15-03: Implementar Test Intelligence e seleção conservadora de testes: **fechar como não planejada**
- [#116](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/116) KE-M15-04: Entregar relatório de impacto e risco arquitetural para agentes: **fechar como não planejada**

### M16: memória de experiência

- [#117](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/117) KE-M16-01: Definir contrato interoperável de experiência de engenharia: **fechar como não planejada**
- [#118](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/118) KE-M16-02: Implementar captura de experiências verificadas pós-tarefa: **fechar como não planejada**
- [#119](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/119) KE-M16-03: Implementar consolidação, contradições e expiração de experiências: **fechar como não planejada**
- [#120](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/120) KE-M16-04: Integrar recuperação de experiências ao Context Compiler: **fechar como não planejada**
- [#121](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/121) KE-M16-05: Qualificar memória compartilhada entre consumidores independentes: **fechar como não planejada**

### M17: maturidade e adoção

- [#122](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/122) KE-M17-01: Definir matriz de adoção e rollout multirrepositório: **fechar como não planejada**
- [#123](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/123) KE-M17-02: Implementar otimizações econômicas selecionadas por evidência: **fechar como não planejada**
- [#124](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/124) KE-M17-03: Qualificar escalabilidade, resiliência e operação contínua: **fechar como não planejada**
- [#125](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/125) KE-M17-04: Executar benchmark estratégico independente de produtividade: **fechar como não planejada**
- [#126](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/126) KE-M17-05: Gate de maturidade 9,5, release qualificada e plano de evolução: **fechar como não planejada**
- [#127](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/127) Programa estratégico KE-M11–KE-M17: alcançar maturidade 9,5/10 (épico): **fechar como não planejada**

### M18: inteligência assistida

- [#130](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/130) KE-M18-01: Contrato de análise especializada e fronteiras com Agent Runtime: **fechar como não planejada**
- [#131](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/131) KE-M18-02: Qualificar adaptadores Codex SDK, App Server e Claude Agent SDK: **fechar como não planejada**
- [#132](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/132) KE-M18-03: Adaptive Knowledge Intelligence e admissão econômica: **fechar como não planejada**
- [#133](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/133) KE-M18-04: Deep Repository Analysis, enriquecimento e validação de conhecimento: **fechar como não planejada**
- [#134](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/134) KE-M18-05: Qualificar benefício, interoperabilidade e custo da inteligência assistida: **fechar como não planejada**
