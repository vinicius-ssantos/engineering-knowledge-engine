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

---

## Próximas changes (priorizadas por impacto)

### Prioridade 1 — Segurança e Correções Imediatas

| Change | Descrição | Esforço |
|--------|-----------|---------|
| [`security-hardening`](../openspec/changes/security-hardening/proposal.md) | SEC-1: filtro repositório em searchVector; SEC-2: validação token opcional; rate limiting Bucket4j; `Files.list()` leak fix | Baixo |
| [`test-coverage`](../openspec/changes/test-coverage/proposal.md) | 16 testes ausentes: null query, egress truncation, limit validation, QualificationRunner error branches, RetrievalService unit tests | Baixo |

### Prioridade 2 — Qualidade de Recuperação

| Change | Descrição | Esforço |
|--------|-----------|---------|
| [`chunk-overlap`](../openspec/changes/chunk-overlap/proposal.md) | Overlap 15% (300 chars), resize para 2000 chars; backed by Vectara/NAACL 2025 | Médio |
| [`multilang-fts`](../openspec/changes/multilang-fts/proposal.md) | FTS language configurável por repo (default `'simple'`); índice GIN | Médio |
| [`retrieval-performance`](../openspec/changes/retrieval-performance/proposal.md) | N+1 query → batch `ANY(?)`; pool reduction 1000→200; EmbeddingProbe static options; DIGEST single source | Baixo |
| [`indirect-injection-defense`](../openspec/changes/indirect-injection-defense/proposal.md) | `InjectionFilter` para padrões de prompt injection em chunks nao_confiavel | Médio |

### Prioridade 3 — Infra e Operabilidade

| Change | Descrição | Esforço |
|--------|-----------|---------|
| [`schema-migrations`](../openspec/changes/schema-migrations/proposal.md) | Flyway para versionamento de schema; elimina DDL manual | Baixo |
| [`rag-observability`](../openspec/changes/rag-observability/proposal.md) | Actuator + Micrometer; `ke.retrieval.latency`, `ke.embedding.latency`; FaithfulnessEvaluator | Médio |
| [`ci-hardening`](../openspec/changes/ci-hardening/proposal.md) | Dependabot weekly; matrix JDK 21+25; dependency-review security scan | Baixo |
| [`hnsw-tuning`](../openspec/changes/hnsw-tuning/proposal.md) | ef_construction=128, ef_search=100; baseline +4% recall estimado | Baixo |

---

## Ordem de execução sugerida

```
security-hardening → test-coverage → retrieval-performance
     ↓
schema-migrations → chunk-overlap → multilang-fts
     ↓
ci-hardening → hnsw-tuning → indirect-injection-defense → rag-observability
```

`schema-migrations` deve preceder `chunk-overlap` e `multilang-fts` pois ambas precisam de migrations V2/V3.

---

## Backlog futuro (não priorizado)

- **Upgrade de modelo**: qwen3-embedding:4b quando hardware permitir (salto significativo no MTEB multilingual).
- **Spring AI QuestionAnswerAdvisor**: adotar o pipeline declarativo do Spring AI para Micrometer-native tracing.
- **Fusão α-weighted**: alternativa ao RRF para corpora onde vetorial lidera claramente o lexical.
- **API versioning**: prefixo `/v1/` + content negotiation para evolução sem quebra.
- **Multi-tenant**: isolar índice por workspace/organização.
- **Re-indexação incremental**: detectar mudança de modelo e re-indexar apenas chunks afetados.
