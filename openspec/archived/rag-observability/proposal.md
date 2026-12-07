## Why
O projeto qualificou 92% Recall@10 e p95 264ms em benchmark offline, mas não há medição online: não sabemos se em produção a qualidade se mantém, quais queries falham, nem o custo por consulta. Pesquisa de RAG de 2025 identifica "faithfulness" (resposta fundamentada nos chunks recuperados) como a métrica mais crítica de produção — e ela não pode ser medida offline.

O Spring AI 2.1 inclui integração nativa com Micrometer para rastrear latência e tokens por etapa do pipeline, mas o projeto usa `JdbcTemplate` diretamente, bypassing esse tracing.

## What Changes
- Adicionar `spring-boot-starter-actuator` e `micrometer-registry-prometheus` para expor `/actuator/prometheus`.
- Instrumentar `HybridRetrievalService.search()` com `Timer` Micrometer: `ke.retrieval.latency` por modo (lexical/vector/hybrid).
- Instrumentar `EmbeddingProbe.generate()` com `Timer` Micrometer: `ke.embedding.latency`.
- Adicionar contador `ke.retrieval.chunks_returned` e `ke.injection.blocked_total`.
- Criar `FaithfulnessEvaluator`: amostrador que, para 10% das queries (configurável via `ke.eval.sample-rate=0.1`), armazena (queryHash, chunks, resposta) em tabela `ke_evaluation` para avaliação assíncrona posterior.
- Expor endpoint `GET /actuator/health` com check de conectividade Ollama e pgvector.

## Impact
Adiciona ~2MB de dependências (Actuator + Micrometer). `FaithfulnessEvaluator` requer nova tabela `ke_evaluation` (migration Flyway). Nenhuma mudança no contrato da API de contexto. Prometheus scraping opcional — sem ele, as métricas ficam visíveis apenas via `/actuator/metrics`.
