# Sétima rodada — recuperação especializada e inteligência de código

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO.
Revisão da main observada: c8dadd878063148f3b610c43f57f42223776520c. Épico #26. Complementa [sexta rodada](KE-inteligencia-temporal-produtividade.md) e [inventário](KE-M7-spring-ai.md). Escopo: 62 avaliações técnicas (52 KE-M7, 3 KE-M8, 3 KE-M9, 4 KE-M10). Nenhuma adoção automática.

## 1. Atualizações upstream

Spring AI 2.1.0 GA permanece candidato estável utilizado no pom; 2.1.1 tem milestone prevista para 17/12/2026, não é release disponível. Apache Lucene 10.6.1 foi anunciado em 08/12/2026; Eclipse JGit 8.0.0 em 09/12/2026, com mínimo Java 25 em vez de 17. O pom do KE declara Java 21 e CI usa JDK 25. Não confundir compilação/CI em JDK 25 com autorização para exigir Java 25 no runtime. Confirmar versões e artefatos efetivamente disponíveis, licenças, dependências transitivas, advisories e compatibilidade em #27/#81. Não instalar nesta rodada.

## 2. #88 — Recuperação lexical especializada (KE-M10-03, P1)

ServicoRecuperacaoHibrida.java usa to_tsvector('portuguese', conteudo), plainto_tsquery, DISTINCT caminho e LIMIT 1000 sem ranking explícito; a busca vetorial ordena por distância com DISTINCT caminho, e a seleção final recupera o primeiro chunk. #39 já trata correção de ranking/trecho/revisão; esta issue compara análise lexical especializada após baseline corrigida (#80).

Código requer tratamento de identificadores exatos, nomes qualificados, camelCase, snake_case, símbolos, caminhos, stack traces e siglas; documentação PT-BR/EN exige análise linguística apropriada. Comparar A: PostgreSQL FTS corrigido; B: FTS com campos de símbolos/caminho, configuração simple e portuguesa conforme campo, índices de expressão e ranking explícito; C: Apache Lucene embarcado (Apache-2.0, versão 10.6.1 candidata), BM25Similarity e WordDelimiterGraphFilter. A documentação dessas APIs consultada é de 10.3.1/10.5.2; validar contrato na 10.6.1. Exemplo de tokenização desejada: validateRepositoryScope → validate, repository, scope e identificador original, não presumir configuração padrão. Fixar análise e boosting antes do holdout, ranking determinístico por identidade de chunk, limitar consultas complexas. Usar DocumentRetriever como porta Spring AI candidata sem exigir VectorStore. Lucene não requer Elasticsearch ou OpenSearch.

PostgreSQL permanece autoridade de conteúdo/escopo/revisão. Se índice derivado, registrar geração, publicar somente versão completa, revalidar candidatos contra autorização e revogação; falha de sincronização não libera conteúdo. Comparar Recall@10/MRR/nDCG por trecho, consultas exatas e semânticas, p95, indexação, storage, RAM e resultado downstream #87. Testar caminhos iguais em repos distintos, símbolos homônimos/overload, atualização e revogação, limites e ausência de índice. GO só se ganho incremental versus FTS especializado justificar manutenção; NO-GO se alternativa simples suficiente. Rollback desativar Lucene, sem ampliar escopo.

## 3. JGit para leitura imutável e diff incremental (#66/#82)

IngestaoCorpusRunner lê conteúdo do workspace usando commit declarado no inventário, sem verificar correspondência nesse método. ServicoIngestao gera embedding antes de INSERT ON CONFLICT DO NOTHING. Avaliar JGit (biblioteca externa Eclipse) TreeWalk/ObjectReader e DiffFormatter versus Git CLI somente leitura. As APIs consultadas incluem documentação JGit 6.4; validar nomes e semântica na versão escolhida. JGit 8.0.0 exige Java 25, portanto ADIAR essa versão para runtime Java 21; comparar série 7.x (7.8.0 publicada, verificar patch/advisory e JDK mínimo real), sem alterar runtime por conveniência.

Pipeline candidato: resolver repo/SHA autorizado, comparar árvores de revisões, ler blobs imutáveis, classificar inclusão/remoção/alteração/rename, reutilizar embedding apenas se conteúdo+transformação+modelo/digest compatíveis, persistir nova geração e publicar atomicamente. Mesmo blob em caminho diferente pode mudar contexto estrutural e autorização; cache não é evidência nem autoridade. Testar SHA inválido, objetos ausentes, symlink/gitlink/LFS, Unicode, tamanho e codificação, rename/deleção, branches divergentes, conteúdo idêntico com contexto diferente, crash e restart. Comparar resultado incremental com full scan de referência byte a byte e por identidade de trecho. Não executar hooks, checkout ou scripts do repo para ler blobs. Medir chamadas evitadas, duração, RAM/disco, consistência e complexidade; GO só se ganho ou redução de risco versus CLI; rollback leitura de objetos Git pelo CLI. Licença exata do artefato e dependências a fixar antes do laboratório.

## 4. Tree-sitter e Code Property Graph (#40/#85/#63)

Tree-sitter é gerador de parser e biblioteca de análise incremental que produz CST e tolera código incompleto. Alternativa para Java, Kotlin e outras linguagens; não substitui resolução semântica de tipos. Avaliar bindings Java, gramáticas e requisitos nativos com versões/licenças fixadas, em processo limitado quando necessário. Comparar JavaParser/AST, Tree-sitter/CST, OpenRewrite LST e SCIP por cobertura, precisão, offsets Unicode/linhas, nós ERROR/MISSING, tempo/RAM e atualização incremental. Nenhuma dependência JNI obrigatória; fallback textual preserva original.

Joern é ferramenta externa que produz Code Property Graph, combinando estrutura sintática, fluxo de controle e dados; avaliar consultas de impacto que não são resolvidas por AST/LST/SCIP. Não tratar arestas de análise estática como chamadas observadas nem prova de segurança. Importar relações qualificadas para o grafo próprio, com repo/SHA/linhas, tipo de relação, evidência e incerteza; testar resolução incompleta, reflection, múltiplos destinos, autorização/revogação e ciclos. Fixar release, licença e tamanho dos artefatos, executar parser em ambiente isolado sem rede e limitar memória/tempo. A ferramenta é potencialmente pesada; NO-GO/ADIAR caso as alternativas leves bastem. Não instalar servidor Joern ou novo banco de grafos por padrão.

## 5. #89 — Late Interaction e sparse/multivetorial (KE-M10-04, P2)

O contrato Spring AI EmbeddingModel retorna float[] por entrada; schema do KE vector(1024) representa embedding único por chunk. Late interaction mantém vetores por token e usa MaxSim (para cada token da consulta, escolher a maior similaridade com tokens do documento e somar resultados; normalização/máscaras conforme modelo). Exemplo sintético de custo de elementos: 200 tokens × 128 dimensões × 4 bytes = 102.400 bytes, contra 4.096 bytes de um vetor float32 de 1024 dimensões, aproximadamente 25 vezes mais. Não inclui índices, overhead, compressão ou quantização; não é medição real. Distinguir redução dimensional (Matryoshka), precisão (halfvec) e multiplicidade de vetores.

Alternativas: A, denso Qwen3 atual + FTS/RRF corrigidos; B, MaxSim como reranking somente de top-K autorizados (10/20/50, candidatos a pré-registro); C, BGE-M3 (dense/sparse/multi-vector). O model card BAAI/bge-m3 declara MIT e 1024 dimensões densas, limite de 8192 tokens; fixar revisão de pesos, licença de runtime, tokenizer e artefatos. Não presumir que todo export ONNX ou Ollama oferece saídas sparse/multi-vector. ColBERTv2.0 é alternativa com licença MIT indicada no card; Jina ColBERT v2-64 está sob CC-BY-NC-4.0, inadequado para adoção comercial sem licença compatível. Não executar trust_remote_code sem auditoria e sandbox; nenhum download ou modelo instalado nesta rodada.

Porta opcional DocumentRetriever/adaptador com contratos explícitos, não forçar multivetor no EmbeddingModel atual. Começar reranking top-K, não índice multivetorial integral. Testar MaxSim com fixture determinística de referência, máscaras/normalização, tokens vazios, símbolos, PT-BR/EN, vetores incompatíveis, cache e revogação. Comparar cross-encoder/Decision Model (#38), dense/RRF, sparse e late interaction com mesma baseline, medir recall, MRR, nDCG, p95, RAM/VRAM, disco, ingestão e qualidade de tarefa #87. Fixar limiares/holdout antes; GO somente com ganho incremental e recursos admitidos; rollback denso/FTS sem misturar espaços.

## 6. Disposições e sequência

#88 P1 e #89 P2 são issues novas em KE-M10. JGit, Tree-sitter e CPG refinam #66/#82/#40/#85/#63; #39/#38 incorporam comparação lexical/late interaction. #26 consolida. Priorizar #80/#39/#46/#66/#61 antes de novas representações; #87 mede produtividade. Não ampliar KE-M7, não adotar Elasticsearch/Sourcegraph/Joern servidor ou banco extra sem lacuna medida. OpenSpec e ADR PT-BR, testes e gates técnicos, sem gates humanos obrigatórios, sem chamadas pagas/egress/produção não autorizados. Nenhum benchmark ou instalação realizado; demais versões/licenças não fixadas são condição de entrada.

## 7. Referências

- https://github.com/spring-projects/spring-ai/releases e https://github.com/spring-projects/spring-ai/milestones
- https://lucene.apache.org/core/corenews.html
- https://lucene.apache.org/core/10_5_2/core/org/apache/lucene/search/similarities/BM25Similarity.html
- https://lucene.apache.org/core/10_3_1/analysis/common/org/apache/lucene/analysis/miscellaneous/WordDelimiterGraphFilter.html
- https://projects.eclipse.org/projects/technology.jgit/releases/8.0.0
- https://projects.eclipse.org/projects/technology.jgit/releases/7.8.0
- https://download.eclipse.org/jgit/site/6.4.0.202211300538-r/apidocs/org/eclipse/jgit/diff/DiffFormatter.html
- https://tree-sitter.github.io/tree-sitter/
- https://docs.joern.io/ e https://cpg.joern.io/
- https://docs.spring.io/spring-ai/reference/api/embeddings.html
- https://huggingface.co/BAAI/bge-m3
- https://huggingface.co/colbert-ir/colbertv2.0
- https://huggingface.co/jinaai/jina-colbert-v2-64
- https://github.com/FlagOpen/FlagEmbedding

## 8. Publicação

CI da PR #62 na revisão 8eecf46279205a5226c8f653784274384d7bf700: SUCCESS, workflow 48553014250, mergeState CLEAN confirmado via GH CLI. Revisões registradas: nenhuma; AGENTS.md exige revisão automatizada e evidência SHA, portanto não confundir CI com revisão. A presente atualização muda SHA e exige revalidação. Gateway Primary explica github.milestone_create como TOOL_NOT_ALLOWED; negação anterior de escopo do repo segue sem evidência de regularização. Não contornar autorização. Milestones nativas pendentes. Nenhuma alteração funcional nesta rodada.
