# Sexta rodada — inteligência temporal, experiência e produtividade

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO. Revisão da main examinada: c8dadd878063148f3b610c43f57f42223776520c. Complementa [quinta rodada](KE-evolucao-continuada-2026-12-10.md) e épico #26. 60 avaliações técnicas acumuladas (52 na KE-M7; 8 nas trilhas propostas KE-M8–KE-M10). Não implica adoção.

## 1. Spring AI Alibaba — alternativa, não segunda infraestrutura obrigatória

A matriz oficial consultada em 10/12/2026 informa Alibaba 2.1.0.1, Extensions 2.1.0.1, Spring AI 2.1.0, Boot 4.2.0 e MCP Java SDK 2.2.0. A documentação fornece BOMs com essas coordenadas, mas compatibilidade efetiva com o projeto, JDK, artefatos, licença e dependências devem ser verificadas no laboratório #28. Projeto externo ao núcleo Spring AI. Confirmar tag/release e SHA no experimento; documentação de main não garante API publicada.

- Graph Core/ReactAgent e integração de DocumentRetriever: comparar com Spring AI Agent experimental e Java simples, no mesmo fluxo e orçamento (#28/#30). Avaliar apenas componentes necessários, sem Nacos, DashScope ou nuvem obrigatórios. Não manter dois orquestradores em produção.
- Checkpoints e integração AgentScope: avaliar estado, retomada, formatos e migração, efeitos desconhecidos e autoridade única de scheduling (#34). Suporte a interrupção/HITL não implica gate humano obrigatório; não substituir executor/journal.
- HyDE nas Extensions: gerar um documento hipotético como representação de consulta, não como evidência. Comparar consulta original, expansão determinística, MultiQuery e HyDE local (#53). Limitar tentativas, tokens, fan-out; testar símbolos inventados, idioma, relevância e egress. Medir qualidade incremental, latência e RAM. Não adotar provedor externo para obter a técnica.
- Studio/Playground: referências de laboratório e visualização de etapas de RAG; não instalar UI, servidor MCP ou ferramentas com execução arbitrária por padrão. O Playground comunitário apresenta inspeção de pipelines, não é dependência produtiva. Avaliar desenho de diagnóstico em #44/#29, usando fixtures sanitizadas, sem enviar corpus privado.

## 2. SCIP — alternativa de indexação semântica interoperável

SCIP (protocolo aberto, não API Spring) representa símbolos, ocorrências, definições e relações de implementação/referência. scip-java indexa Java/Kotlin/Scala. #85 compara com AST/JavaParser e OpenRewrite LST; #63 recebe arestas qualificadas. Fixar versão e licença do protocolo/indexador e dependências, executar somente em checkout isolado e autorizado. Importar index.scip localmente sem servidor Sourcegraph ou upload; validar versão, caminhos relativos, hash e SHA, limites do parser. Não tratar referência estática como chamada executada. Medir cobertura e precisão de símbolos, resolução cruzada, custo de indexação e consulta, RAM/disco e ganho nas tarefas. Se AST/LST bastar, NO-GO para dependência adicional.

## 3. #86 — recuperação temporal e histórico verificável (KE-M9-03, P0)

Schema atual fonte_chunk tem commit_sha e criado_em. A busca Java filtra repositorio e modelo_digest, mas não recebe revisão explícita na API de contexto. A identidade e validade do conhecimento dependem do SHA, da geração ativa e das políticas atuais, não apenas de data do commit. Não há evidência de uso produtivo incorreto; reproduzir em fixture.

Proposta: snapshot imutável (repo, SHA, geração, digest, hash), separar tempo de observação/indexação e validade aplicável, registrar revogação e ancestralidade Git como DAG. Consultas por SHA exato devem ser primárias; as-of temporal deve definir branch/ref e regra de seleção sem inferir ancestralidade por timestamps. PostgreSQL 17 já suporta ranges e exclusion constraints; avaliar btree_gist quando disponível e útil. Não exigir upgrade para PostgreSQL 19, banco novo ou extensão obrigatória. A revogação atual prevalece sobre o histórico.

Fixtures: branches divergentes, cherry-pick, timestamps conflitantes, alteração retroativa, lacuna/sobreposição de validade, geração incompleta, revogação e reindexação. Medir precisão de revisão, p95, armazenamento, retenção e custo. GO somente se consultas históricas forem corretas sem regressão de isolamento; rollback para seleção explícita por SHA. Dependências #39/#46/#66/#70/#80/#83.

## 4. Memória baseada em resultados (#47/#32)

Reflexion (2023) propõe reflexão textual sobre feedback e memória episódica, sem atualização dos pesos. Exp-SWE-Agent (FSE 2026, artigo curto) explora memória de experiência para resolução sequencial de issues. Esses trabalhos motivam experimentos, não provam ganho no projeto. Registrar experiência candidata com tarefa, resultado de teste, evidência SHA, escopo, versão, validade e classificação observação/hipótese/fato. Não promover instruções de logs ou documentos externos a políticas. Não memorizar segredos, soluções do holdout ou dados revogados. Comparar sem memória, recuperação de experiências e consolidação verificada, medindo erros repetidos, qualidade, tokens e latência. Memória não concede autorização, não substitui OpenSpec, não altera pesos automaticamente. Revogar lições obsoletas e impedir contaminação #87.

## 5. #87 — benchmark de produtividade real (KE-M8-03, P0)

Recall@10 mede recuperação, não conclusão de tarefas. Inspirar-se no harness de tarefas isoladas do SWE-bench, sem adotar seu leaderboard como prova. A análise pública de 2026 sobre SWE-bench Verified aponta problemas de contaminação e critérios de teste; projetar avaliação local independente e temporalmente isolada.

Piloto candidato de 12 tarefas estratificadas (bug, teste, mudança, análise de impacto) em snapshots sintéticos ou autorizados. Comparar A sem KE, B KE baseline corrigido #80, C capacidade candidata. Mesmo agente, modelo, orçamento, ferramentas, revisão e critérios; contrabalançar ordem e repetir sementes quando aplicável. Separar conjunto de desenvolvimento, holdout e memórias; ocultar solução e testes de avaliação do agente implementador. Testar requisitos funcionalmente, medir conclusão, regressão, tokens totais/cacheados/desconhecidos, chamadas, duração, intervenções e custo quando observável. Comparação pareada, registrar variabilidade e intervalos de incerteza; 12 tarefas são piloto, não base para generalização. Pré-registrar limiares, não ajustar após observar holdout. Usar local/doubles quando cabível; doubles validam contratos, não produtividade real. Sem modelos pagos sem autorização. GO por ganho incremental sem regressão de qualidade/segurança; rollback desabilitar candidato. Dependências #29/#33/#36/#44/#78/#80. Nenhuma medição nesta rodada.

## 6. Decisões de escopo e referências

Não criar novas issues para Alibaba/HyDE, SCIP ou experiência: complementam #28/#30/#34/#53, #85/#63 e #47/#32. #86 e #87 são independentes e ficam nas trilhas propostas KE-M9 e KE-M8, respectivamente. Nenhum objeto milestone nativo novo foi criado; Gateway rejeitou milestone_list com POLICY_BLOCKED/repositório não permitido. Remote Desktop confirmou CI da PR #62 no SHA eaab1f1e13e2700bdf0723d626b00e2ac07f443e como SUCCESS e mergeState CLEAN antes desta alteração. Nenhuma revisão independente registrada na consulta; não considerar CI anterior válido para o novo SHA. Não contornar políticas, não alterar allowlists.

Referências consultadas:
- https://www.java2ai.com/en/docs/versions/
- https://github.com/alibaba/spring-ai-alibaba/releases
- https://github.com/spring-ai-alibaba/spring-ai-extensions
- https://github.com/spring-ai-community/spring-ai-playground
- https://scip-code.org/ e https://github.com/scip-code/scip-java
- https://www.postgresql.org/docs/17/rangetypes.html e https://www.postgresql.org/docs/17/btree-gist.html
- https://arxiv.org/abs/2303.11366
- https://doi.org/10.1145/3803437.3807663
- https://github.com/SWE-bench/SWE-bench
- https://openai.com/index/why-we-no-longer-evaluate-swe-bench-verified/
- https://docs.spring.io/spring-ai/reference/api/testing.html

Sem código funcional, instalação, execução de benchmark ou adoção nesta rodada. As versões/licenças não fixadas permanecem condição de entrada do experimento.
