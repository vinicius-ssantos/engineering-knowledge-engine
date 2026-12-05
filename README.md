# Engineering Knowledge Engine

Protótipo qualificado de recuperação vetorial de documentação de engenharia. Decisão KE-M5: **GO** (vetorial 92% Recall@10, p95 264ms). KE-M6: **GO** (6 condições satisfeitas; opt-in por tipo, TTL ≤ 24h, exclusões obrigatórias aplicadas).

Comece por [roadmap](docs/ROADMAP.md), [governança](AGENTS.md) e [OpenSpec](openspec/changes/bootstrap-knowledge-engine/proposal.md).

## Estado dos milestones

| Milestone | Decisão | Detalhe |
|-----------|---------|---------|
| KE-M0: fundação e gate | **GO** | `qualificar_m0.py` → GO, CI 39s, recursos QUALIFIED |
| KE-M1: protótipo pgvector | **GO** | p95 248ms, 241 chunks, 75 documentos indexados |
| KE-M2: indexação incremental | **GO** | diff/invalidação versionada, RRF híbrido |
| KE-M3: API de contexto | **GO** | fail-closed, exclusão de segredos, auditoria |
| KE-M4: integração opt-in | **GO** | fallback automático, deduplicação, rollback |
| KE-M5: qualificação | **GO** | vetorial 92% Recall@10, MRR 0.63, p95 264ms |
| KE-M6: escopo multi-repo | **GO** | 6 condições satisfeitas; código+issues+PRs com opt-in, TTL e exclusões |

## Pipeline Java (sem Python)

```bash
# API de contexto REST (POST /api/contexto)
./mvnw spring-boot:run -Dspring-boot.run.profiles=recuperacao-pgvector,contexto-api

# Gate de qualificação GO/NO-GO
./mvnw spring-boot:run -Dspring-boot.run.profiles=qualificacao
./mvnw spring-boot:run -Dspring-boot.run.profiles=qualificacao -Dspring-boot.run.arguments=--require-go
```

Componentes Java: `FiltroSegredos`, `ServicoRecuperacaoHibrida` (RRF), `ContextoApiController`, `IntegracaoOptinService`, `QualificacaoRunner`.

## Executar testes

```bash
# Python offline (sem DB)
python -m unittest discover -s tests -v

# Java offline
./mvnw test   # JAVA_HOME=/path/to/jdk21+

# Integração pgvector (requer Ollama + DB)
KE_M1_DSN=postgresql://user:pass@host:port/db ./mvnw test
```

## Ingestão do corpus

```bash
# M1: documentação Markdown
python scripts/ingerir_m1.py --pilot-dir ~/workspace --dsn "$KE_M1_DSN"

# M6: código-fonte com opt-in explícito (requer migração de esquema antes)
python scripts/migrar_schema_m6.py --dsn "$KE_M1_DSN"
python scripts/ingerir_m6_optin.py --repo ~/workspace/meu-repo \
    --repositorio meu-repo --sha HEAD --tipo codigo --dsn "$KE_M1_DSN"

# Gate KE-M6: verifica as 6 condições de adoção
python scripts/decidir_m6_adocao.py
python scripts/decidir_m6_adocao.py --require-go  # sai com código 2 se não for GO
```

## Gate de prontidão

```bash
# Python
python scripts/qualificar_m0.py            # 0 = integridade OK
python scripts/qualificar_m0.py --require-go  # 2 = decisão != GO

# Java (equivalente)
./mvnw spring-boot:run -Dspring-boot.run.profiles=qualificacao
```

## Pré-requisitos

- JDK 21+ (CI: JDK 25)
- Python 3.12+ com `psycopg` para testes de integração
- Ollama em `http://127.0.0.1:11434` com `qwen3-embedding:0.6b`
- PostgreSQL 17 + pgvector 0.8.7 via `KE_M1_DSN`

## Evidências

| Arquivo | Conteúdo |
|---------|----------|
| `benchmark/decisao-m5.json` | GO vetorial, 50 queries holdout |
| `benchmark/decisao-m6.json` | Escopo KE-M6 base, 6 condições listadas |
| `benchmark/decisao-m6-adocao.json` | KE-M6 GO, todas as 6 condições PASS |
| `benchmark/modelo-ameacas-aceito-m6.json` | Aceite formal do modelo de ameaças |
| `benchmark/valor-incremental-m6.json` | 0% hit docs-only → 90% hit code-aware |
| `benchmark/custo-recursos-m6.json` | RAM 6,1 MiB incremental (0,15% do limite) |
| `benchmark/valor-incremental.json` | +65,5% vs lexical, 90,5% misses recuperados |
| `benchmark/medicao-recursos-windows-2026-12-05.json` | Recursos host, CI QUALIFIED |
