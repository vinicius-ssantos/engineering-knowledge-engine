# Oitava rodada — eficiência econômica, ranking aprendido e contexto de agentes

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO. Main examinada: c8dadd878063148f3b610c43f57f42223776520c. Épico #26. Complementa [sétima rodada](KE-recuperacao-especializada-codigo.md). 63 avaliações técnicas acumuladas: 52 KE-M7, 3 KE-M8, 3 KE-M9, 5 KE-M10. Nenhuma adoção automática.

## 1. Baseline e escopo

O pom permanece Java 21, Boot 4.2.0 e Spring AI 2.1.0. Spring AI 2.1.0 GA foi anunciado em 20/11/2026; milestone 2.1.1 prevista para 17/12/2026, não tratar como lançada. O ContextoApiController limita resultados a 10 e conteúdo de saída a 50.000 bytes, mas não contabiliza tokens do modelo nem todo envelope serializado. #72 já prevê orçamento e diversidade; esta rodada amplia a comparação, não cria novo controlador. #80/#39/#46/#66 qualificam baseline, ranking, autorização e procedência antes dos experimentos. A economia é hipótese, não resultado medido.

## 2. #90 — Learning to Rank (KE-M10-05, P1)

RRF combina posições e não aprende pesos a partir de rótulos. Avaliar um estágio de ranking sobre candidatos já autorizados, separado de recuperação lexical #88 e reranking neural #38/#89. Comparar RRF corrigido, score linear com pesos definidos em dev, e LambdaMART. RankLib (codelibs, licença BSD declarada) e ltrlib (Apache-2.0 declarado; dependências Scala/backends de ML) são candidatos externos ao Spring AI; versão exata, manutenção, compatibilidade Java 21, licença do artefato e custo devem ser confirmados antes do laboratório. Preferir inferência Java determinística com modelo exportado e versionado; não instalar servidor de treinamento produtivo.

Features: posições lexical/vetorial, correspondência exata de símbolo/caminho, tipo de fonte, distância estrutural, geração/validade e procedência. Autorização, revogação e identidade da revisão são filtros obrigatórios, nunca decisões aprendidas. Não transformar clique ou seleção do agente em rótulo de relevância automaticamente. Usar relevância julgada com evidência e resultado de tarefa verificado. Separar treino/dev/holdout por grupo de consultas, tarefa, repositório, revisão e tempo; pares bilíngues não atravessam splits. Fixar esquema de features, modelo/hash, versão e dados. Testar cold start, dados ausentes, distribuição deslocada, feedback malicioso, modelo incompatível, revogação e autorização. Medir nDCG@10, MRR, recall por trecho, p95, CPU/RAM, tempo/recursos de treino e desempenho downstream #87. GO somente se superar alternativa simples dentro dos limites pré-fixados; ADIAR se não há rótulos suficientes. Rollback RRF ou score linear. Não atualizar ranking produtivo automaticamente.

## 3. Compressão de contexto (#72, P1 complementar)

LLMLingua-2 (Microsoft Research, ACL 2024) modela compressão extrativa como classificação de tokens. Repositório MIT; fixar versão de biblioteca, licença dos pesos, tokenizer e backend separadamente. É externo ao Spring AI e a implementação oficial é Python; não adicionar runtime Python de produção por padrão. CompressionQueryTransformer do Spring AI serve para transformar histórico+consulta em consulta independente, não é compressor de documentos.

Comparar A: truncamento e limite de bytes atuais; B: seleção extrativa determinística por AST, sentenças, trechos completos e MMR; C: LLMLingua-2 local isolado. Separar contexto normativo imutável e dados recuperados. Preservar assinaturas, literais, identificadores, negações, cláusulas de autorização e citações. Código não deve ser alterado e exibido como original; toda seleção mapeia para linhas/bytes/hash e permite consultar fonte autorizada. Se não for possível manter informação crítica, rejeitar compressão/sinalizar contexto insuficiente. Evitar novo egress para compressor. Medir tokens reais quando observáveis, bytes do envelope, custo do compressor, latência, perda semântica e qualidade final #87. Exemplo matemático: 20.000 tokens × 60% = 12.000, redução de 8.000, não economia líquida nem garantia de cotas. Rollback seleção original qualificada, respeitando orçamento. Não comprimir instruções mandatórias, não aceitar redução de qualidade não prevista.

## 4. Roteamento econômico (#33, P1 complementar)

RouteLLM (LMSYS, framework de pesquisa publicado em 2024; código Apache-2.0 declarado) explora roteamento entre modelos por limiar de custo/qualidade. Candidato externo, não API Spring AI. Comparar seletor econômico existente, regra determinística por tipo de tarefa, cascata de modelos e roteador calibrado. Treinar/calibrar com resultados de tarefas de engenharia #87, não assumir que dados de preferência de chat generalizam para código. Fixar versões/licenças de dados, pesos e execução; usar fixtures offline antes de inferência autorizada.

Admissão antecede roteamento: autorização econômica, escopo de egress, capacidades, RAM/VRAM, disponibilidade e orçamento global. Roteador nunca concede FinancialGrant, amplia escopo ou escolhe modelo pago não admitido. Avaliar cobertura, abstenção, calibração, qualidade por classe, custo total (inclusive falhas e escalonamento), p95 e recursos; comparar política determinística. Não criar outro Model Gateway nem servidor RouteLLM produtivo. GO se redução de custo por sucesso sem regressão de segurança/qualidade; rollback seletor existente. Se faltam metadados reais de consumo, reportar desconhecido.

## 5. Otimização de prompts (#76, P2 complementar)

DSPy (Python, código MIT; releases e versão estável devem ser fixadas) documenta MIPROv2, busca de instruções/exemplos, e GEPA, otimização reflexiva. Usar como laboratório offline e fonte de técnicas, não dependência de runtime Java. Comparar template versionado atual, variantes determinísticas e otimização com orçamento limitado. Objetivo: métrica composta de requisitos/testes independentes, qualidade, tokens e latência, com restrições de segurança mandatórias e sem permitir otimizador modificar política. Dividir dados dev/holdout; impedir contaminação de solução, memória e exemplos. Registrar custo de busca, tentativas, versão, hash, métricas, modelo e origem de templates. Não alterar pesos/modelos por padrão; não promover prompt automaticamente sem gates. Medir custo amortizado em volumes declarados e não amortizado; rollback por hash. GO somente com melhoria replicável. ADIAR se falta corpus ou autorização de inferência. DSPy não substitui PromptTemplate nem OpenSpec.

## 6. Recuperação hierárquica e decomposição (#65/#53)

RAPTOR (ICLR 2024) propõe árvore de agrupamentos e resumos em diferentes níveis. Comparar com hierarquia extrativa de arquivos, seções e símbolos, pai-filho #65 e GraphRAG #63. Resumo é sinal de recuperação, não evidência; sempre resolver folhas originais autorizadas e revisar revogação/SHA. Limitar profundidade, fan-out, indexação e reindexação; medir multi-hop, tokens, p95 e custo. Não adotar geração de resumos se hierarquia determinística suficiente; rollback pai-filho.

Distinguir multi-query (alternativas de uma intenção) de query decomposition (subproblemas diferentes que precisam ser reunidos). Comparar regra/AST, expansão e decomposição tipada limitada, com plano de subconsultas, dependências e orçamento; unir evidências por identidade e não promover resultado intermediário a fato. LangChain4j Advanced RAG documenta QueryRouter, ContentAggregator e transformadores: referência externa de design, não segundo framework de produção. Avaliar somente lacuna real frente a Modular RAG Spring AI. GO mediante evidência #87.

## 7. Spring AI Agent 0.8.0 — contratos específicos a qualificar (#30/#34/#43)

O anúncio de 03/12 e artigo ModelGraphAgent de 09/12 descrevem ExecutionContextPropagation, contextos aninhados, subgraphs, subagents e AgentTools.asToolCallback. DELEGATED propaga pedido/resposta; branches paralelas FORKED trabalham em cópia da conversa e retornam saída, sem merge da conversa. Contextos isolados são alternativa. Storage produzido pelo run deve ser serializável; atributos recebidos são herdados e reatribuídos ao retomar, não persistidos no checkpoint. Confirmar API exata na 0.8.0. Testar revalidação de identidade e escopo no resume, não confiar em storage serializado ou LLM; minimizar contexto propagado a cada subagente e medir consumo.

SelectionPolicy oferece estratégias de conclusão de branches, incluindo todos, primeiro resultado e quorum conforme contrato; cancelar uma branch não desfaz efeitos externos nem zera custos. O artigo informa que nó paralelo interrompido reexecuta integralmente; condições de arestas devem ser puras, pois são reavaliadas ao retomar. Testar branches com efeito desconhecido, concorrência, cancelamento cooperativo, journal/fencing, idempotência e contabilização de tentativas perdedoras. SessionFeature/CheckpointFeature não substituem autorização nem dono de scheduling. Utilizar ScriptedChatModel offline para testes de contrato, não para alegar ganho de produtividade. Sem gate humano obrigatório. O framework é experimental, não dependência produtiva aprovada.

## 8. Protocolo econômico downstream (#87)

Custo por tarefa concluída validada = custo total de todas as tentativas / quantidade de tarefas concluídas com testes e requisitos satisfeitos. Se denominador zero, resultado indefinido. Reportar chamadas, tokens totais/cacheados/ausentes, custo de preparação e inferência, latência, qualidade, consumo de CPU/RAM/VRAM e regressões. Não confundir custo API e cota de assinatura. Exemplo hipotético: uma estratégia A completa 8/10 tarefas com 100 unidades de custo (12,5 por sucesso); B completa 5/10 com 70 unidades (14 por sucesso). A segunda reduz gasto bruto, mas piora custo por sucesso. Não usar como resultado do KE. Fixar taxa mínima de conclusão e critérios de segurança antes do ensaio. Incluir tentativas de otimização, treino/rotulação, compressão, branches canceladas e retries. Usar ablações com a mesma baseline, modelo e tarefa, holdout isolado e incerteza. Sem chamada paga não autorizada.

## 9. Disposição

Nova issue #90. Refinamentos #30/#33/#34/#43/#53/#65/#72/#76/#87 e épico #26 (10 atualizações). Não criar issue independente para cada algoritmo sobreposto. Não adicionar Python, outro framework RAG, roteador ou banco produtivo sem valor comprovado. Sem novas milestones propostas nesta rodada; KE-M10 recebe #90 no roadmap. Versões/licenças ainda não fixadas são condição de entrada. Todos os experimentos NÃO TESTADO.

## Referências públicas

- https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now/
- https://github.com/spring-projects/spring-ai/milestones
- https://spring.io/blog/2026/12/03/spring-ai-agent-announcement/
- https://spring.io/blog/2026/12/09/spring-ai-modelgraphagent/
- https://docs.spring.io/spring-ai/reference/api/retrieval-augmented-generation.html
- https://github.com/codelibs/ranklib
- https://github.com/metarank/ltrlib
- https://arxiv.org/abs/2403.12968
- https://github.com/microsoft/LLMLingua
- https://github.com/lm-sys/RouteLLM
- https://github.com/stanfordnlp/dspy/blob/main/docs/docs/learn/optimization/optimizers.md
- https://github.com/stanfordnlp/dspy/releases
- https://proceedings.iclr.cc/paper_files/paper/2024/hash/8a2acd174940dbca361a6398a4f9df91-Abstract-Conference.html
- https://docs.langchain4j.dev/tutorials/rag/

## Publicação

A PR #62 anterior (SHA 7935d39c35aeefcf02581fc4649b4b1debfcaab6) tem workflow 48554871723 SUCCESS; sem reviews registradas na consulta. Nova revisão exige CI e revisão automatizada conforme AGENTS.md. Gateway online, política de repositório anteriormente negou operação de milestone; não alterar permissões nem contornar. Nenhuma biblioteca instalada, benchmark executado ou código funcional alterado nesta rodada.
