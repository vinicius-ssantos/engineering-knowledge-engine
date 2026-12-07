# Roadmap

## Concluído

- Fundação: snapshots fixados, protocolo de benchmark, ameaças e recursos.
- Baseline lexical e protótipo Spring AI/Ollama (embedding qwen3-embedding:0.6b).
- Indexação incremental versionada, RRF híbrido (k=60), procedência e invalidação.
- API de contexto REST (`POST /api/contexto`), autorização fail-closed, egress 50KB.
- Integração opt-in com fallback silencioso e deduplicação por caminho.
- Qualificação e gate GO/NO-GO automatizável (92% Recall@10, p95 264ms).
- Ingestão opt-in de código, issues e PRs (multi-repo: 30 repositórios indexados).
- Refactor: pipeline 100% Java, identifiers em inglês, OpenSpec arquivado.
- **Hardening completo (10 changes)**: security-hardening, test-coverage, retrieval-performance, multilang-fts, chunk-overlap, schema-migrations, ci-hardening, hnsw-tuning, indirect-injection-defense, rag-observability.

---

## Próximas changes (priorizadas por impacto)

Todas as 10 changes do roadmap foram implementadas e arquivadas. Não há changes abertas.

---

## Backlog futuro (não priorizado)

- **Upgrade de modelo**: qwen3-embedding:4b quando hardware permitir (salto significativo no MTEB multilingual).
- **Spring AI QuestionAnswerAdvisor**: adotar o pipeline declarativo do Spring AI para Micrometer-native tracing.
- **Fusão α-weighted**: alternativa ao RRF para corpora onde vetorial lidera claramente o lexical.
- **API versioning**: prefixo `/v1/` + content negotiation para evolução sem quebra.
- **Multi-tenant**: isolar índice por workspace/organização.
- **Re-indexação incremental**: detectar mudança de modelo e re-indexar apenas chunks afetados.
- **FaithfulnessEvaluator**: amostrador para 10% das queries — requer tabela `ke_evaluation` (Flyway V2).
- **Rate limiting**: Bucket4j com `ke.rate-limit.requests-per-minute=60` (adiado de security-hardening).
- **OllamaHealthIndicator**: health check `/actuator/health` — adiado; HealthIndicator removido no Spring Boot 4.x.
- **Re-indexação com overlap**: re-ingestão do corpus com `TextChunker(2000, 300)` para aproveitar o novo chunking.
