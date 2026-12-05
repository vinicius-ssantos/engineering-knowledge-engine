# Engineering Knowledge Engine

Motor de recuperação híbrida de documentação e código-fonte de engenharia para alimentar LLMs com contexto específico do repositório. Qualificado: 92% Recall@10, p95 264ms. Pipeline 100% Java.

Comece por [roadmap](docs/ROADMAP.md), [governança](AGENTS.md) e [OpenSpec](openspec/changes/bootstrap-knowledge-engine/proposal.md).

## Componentes

| Componente | Perfil Spring | Função |
|------------|--------------|--------|
| `IngestaoCorpusRunner` | `ingestao-corpus` | Lê inventário, chunka e indexa documentos no pgvector |
| `ServicoRecuperacaoHibrida` | `recuperacao-pgvector` | Busca lexical FTS + vetorial + fusão RRF |
| `ContextoApiController` | `contexto-api` | REST `POST /api/contexto`, auth fail-closed, egress 50 KB |
| `IntegracaoOptinService` | `integracao-optin` | Fallback silencioso, deduplicação por caminho |
| `QualificacaoRunner` | `qualificacao` | Lê benchmarks JSON, verifica thresholds, GO/NO-GO |
| `FiltroSegredos` | — | 8 padrões regex removem credenciais antes do egress |
| `ChunkadorTexto` | — | Divide texto em chunks de 1400 chars para indexação |

## Como rodar

```bash
# API de contexto REST (POST /api/contexto)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=recuperacao-pgvector,contexto-api

# Ingestão de corpus
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=recuperacao-pgvector,ingestao-corpus `
  -Dspring-boot.run.jvmArguments="-Dke.pilot-dir=C:\Users\vinicius\Documents\workspace"

# Gate de qualificação GO/NO-GO
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=qualificacao
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=qualificacao -Dspring-boot.run.arguments=--require-go
```

## Testes

```bash
# Java offline (sem DB/Ollama)
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\mvnw.cmd test

# Integração pgvector (requer Ollama + DB)
$env:KE_DSN = "postgresql://user:pass@host:port/db"
.\mvnw.cmd test
```

## Schema do banco

Aplicar antes da primeira ingestão:

```bash
psql "$KE_DSN" -f src/main/resources/db/schema.sql
```

## Pré-requisitos

- JDK 21+ (CI: JDK 25); `JAVA_HOME` deve apontar para o JDK correto
- Ollama em `http://127.0.0.1:11434` com `qwen3-embedding:0.6b`
- PostgreSQL 17 + pgvector 0.8.7 via `KE_DSN`

## Evidências de qualificação

| Arquivo | Conteúdo |
|---------|----------|
| `benchmark/decisao-m5.json` | Qualificação vetorial: 92% Recall@10, MRR 0.63, p95 264ms |
| `benchmark/valor-incremental.json` | +65,5% vs lexical, 90,5% misses recuperados |
| `benchmark/decisao-m6.json` | Escopo multi-repo: 6 condições de adoção listadas |
| `benchmark/decisao-m6-adocao.json` | Multi-repo GO: todas as 6 condições PASS |
| `benchmark/modelo-ameacas-aceito-m6.json` | Aceite formal do modelo de ameaças |
| `benchmark/medicao-recursos-windows-2026-12-05.json` | Recursos host, CI QUALIFIED |
