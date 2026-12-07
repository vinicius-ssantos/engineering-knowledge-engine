# Engineering Knowledge Engine

Motor de recuperação híbrida de documentação e código-fonte de engenharia para alimentar LLMs com contexto específico do repositório. Protótipo em Java com recuperação vetorial e híbrida. KE-M0 permanece não qualificado até que revisão independente, recursos controlados e CI ligados ao mesmo SHA sejam comprovados.

Comece por [roadmap](docs/ROADMAP.md), [governança](AGENTS.md) e as [changes OpenSpec](openspec/archived/).

## Componentes

| Componente | Perfil Spring | Função |
|------------|--------------|--------|
| `CorpusIngestionRunner` | `ingestao-corpus` | Lê inventário, chunka e indexa documentos no pgvector |
| `HybridRetrievalService` | `recuperacao-pgvector` | Busca lexical FTS + vetorial + fusão RRF |
| `ContextApiController` | `contexto-api` | REST `POST /api/contexto`, política local de um principal e limite de conteúdo |
| `OptinIntegrationService` | `integracao-optin` | Fallback silencioso, deduplicação por caminho |
| `QualificationRunner` | `qualificacao` | Lê benchmarks JSON, verifica thresholds, GO/NO-GO |
| `SecretsFilter` | — | 8 padrões regex removem credenciais antes do egress |
| `TextChunker` | — | Divide texto em chunks de até 2000 chars com overlap de 300 |

## Como rodar

A API escuta em `127.0.0.1` por padrão e exige configuração no servidor: `KE_AUTH_TOKEN`, `KE_AUTH_IDENTITY` e `KE_AUTH_REPOSITORIES` (repositórios separados por vírgula). O cliente envia o token no cabeçalho `X-KE-Token`. Opcionalmente, `KE_AUTH_NORMATIVE_REPOSITORIES` define as fontes normativas; se omitido, todas são não confiáveis. Sem token, identidade ou repositório autorizado, a consulta é negada. A antiga configuração `ke.auth.tokens` não autoriza consultas. Esta política suporta um único principal e ainda requer qualificação antes de exposição operacional.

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

Flyway aplica `V1__initial_schema.sql` ao iniciar com o perfil `recuperacao-pgvector`. O `schema.sql` é mantido como referência. Aplicação manual:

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
| `benchmark/decisao-m5.json` | Resultado histórico vetorial: 92% Hit@10, MRR 0.63, p95 264ms; holdout candidato sem revisão independente |
| `benchmark/valor-incremental.json` | +65,5% vs lexical, 90,5% misses recuperados |
| `benchmark/decisao-m6.json` | Escopo multi-repo: 6 condições de adoção listadas |
| `benchmark/decisao-m6-adocao.json` | Decisão histórica condicional; referências a scripts anteriores à migração Java exigem revalidação |
| `benchmark/modelo-ameacas-aceito-m6.json` | Aceite formal do modelo de ameaças |
| `benchmark/medicao-recursos-windows-2026-12-05.json` | Medição histórica observacional; não qualifica KE-M0 |
