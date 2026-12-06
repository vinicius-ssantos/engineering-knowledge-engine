## 1. Dependências
- [ ] Adicionar ao `pom.xml`: `spring-boot-starter-actuator`, `micrometer-registry-prometheus`.
- [ ] Adicionar ao `application.properties`: `management.endpoints.web.exposure.include=health,metrics,prometheus`, `management.endpoint.health.show-details=always`.

## 2. Métricas Micrometer
- [ ] Injetar `MeterRegistry` em `HybridRetrievalService` e envolver `search()` com `Timer.record()`.
- [ ] Tag por modo: `ke.retrieval.latency{mode=hybrid|lexical|vector}`.
- [ ] Injetar `MeterRegistry` em `EmbeddingProbe` e medir `ke.embedding.latency`.
- [ ] Adicionar `Counter` em `ContextApiController`: `ke.retrieval.chunks_returned` e `ke.injection.blocked_total`.

## 3. Health checks
- [ ] Criar `OllamaHealthIndicator` via `HealthIndicator`: GET `http://ollama/api/tags` → UP/DOWN.
- [ ] Criar `PgVectorHealthIndicator`: `SELECT 1` via JdbcTemplate → UP/DOWN (apenas com profile `recuperacao-pgvector`).

## 4. FaithfulnessEvaluator (opcional/fase 2)
- [ ] Schema: `CREATE TABLE ke_evaluation (id BIGSERIAL, query_hash TEXT, chunks JSONB, timestamp TIMESTAMPTZ, evaluated BOOLEAN DEFAULT false)`.
- [ ] `FaithfulnessEvaluator` como `@EventListener` ou decorator de `ContextApiController`: amostrar via `Math.random() < sampleRate`.
- [ ] Job assíncrono: ler amostras não avaliadas e rodar LLM-as-judge local via Ollama para pontuação de faithfulness.

## 5. Evidência
- [ ] Captura de screenshot ou saída de `/actuator/prometheus` com métricas `ke.*` populadas após 10 queries.
- [ ] Ligar evidência ao commit desta change.
