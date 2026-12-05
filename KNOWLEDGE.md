# KNOWLEDGE — engineering-knowledge-engine

> Contexto para LLMs e onboarding. Atualizar junto com mudanças arquiteturais relevantes.
> **Este arquivo é o template de referência.** Todos os repos do workspace seguem esta mesma estrutura de seções.

## Propósito

Motor de recuperação híbrida (lexical FTS + vetorial pgvector + RRF) de documentação e código-fonte de engenharia. Permite que LLMs respondam perguntas sobre repositórios específicos com chunks rastreáveis por commit SHA, em vez de conhecimento genérico. Qualificado: 92% Recall@10, p95 264ms. Suporta código-fonte, issues e PRs via opt-in.

## Stack principal

| Camada | Tecnologia |
|--------|------------|
| Backend | Java 21, Spring Boot 4.2.0, Spring AI 2.1.0 |
| Embedding | Ollama `qwen3-embedding:0.6b` (1024 dims) |
| Armazenamento vetorial | PostgreSQL 17 + pgvector 0.8.7 |
| Build | Maven Wrapper (`.\mvnw.cmd`) |

## Componentes principais

- **`ServicoRecuperacaoHibrida`** — busca lexical FTS + vetorial + fusão RRF; `@Profile("recuperacao-pgvector")` (`src/main/java/.../ServicoRecuperacaoHibrida.java`)
- **`ContextoApiController`** — REST `POST /api/contexto`, auth fail-closed, egress 50 KB, auditoria por SHA256; `@Profile("contexto-api")` (`src/main/java/.../ContextoApiController.java`)
- **`FiltroSegredos`** — 8 padrões regex removem tokens/senhas antes do egress (`src/main/java/.../FiltroSegredos.java`)
- **`QualificacaoRunner`** — lê benchmarks JSON, verifica thresholds, GO/NO-GO; `@Profile("qualificacao")` (`src/main/java/.../QualificacaoRunner.java`)
- **`IngestaoCorpusRunner`** — lê `inventario-corpus.json`, faz chunking e indexa via `ServicoIngestao`; `@Profile("ingestao-corpus")` (`src/main/java/.../IngestaoCorpusRunner.java`)
- **`ChunkadorTexto`** — divide texto em chunks de 1400 chars por contagem de caracteres, sem dependência Spring (`src/main/java/.../ChunkadorTexto.java`)

## Decisões de arquitetura

- **Pipeline 100% Java:** ingestão, recuperação, API e gate de qualificação são todos Spring Boot
- **RRF (k=60) em vez de pesos fixos:** fusão por posto é mais robusta a distribuições diferentes de score entre lexical e vetorial sem precisar calibrar pesos
- **Profiles Spring em vez de flags de config:** cada componente (`recuperacao-pgvector`, `contexto-api`, etc.) é ativado por `--spring.profiles.active`, permitindo subir só o que é necessário
- **Consulta nunca exposta na resposta:** apenas SHA256 é retornado em `consultaHash` para auditoria sem vazar cleartext

## Dependências críticas

- `KE_DSN` — DSN PostgreSQL com pgvector; sem isso, testes de integração são skipped e a API falha ao subir com profile `recuperacao-pgvector`
- `Ollama` em `http://127.0.0.1:11434` com modelo `qwen3-embedding:0.6b` (DIGEST: `ac6da0dfba84...`) — necessário para ingestão e testes de integração

## Como rodar localmente

```bash
# API de contexto REST
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=recuperacao-pgvector,contexto-api

# Testes offline (sem DB/Ollama)
.\mvnw.cmd test

# Gate de qualificação
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=qualificacao
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=qualificacao -Dspring-boot.run.arguments=--require-go
```

## Gotchas

- Jackson 3.x (Spring Boot 4.x): imports são `tools.jackson.databind.*`, não `com.fasterxml.jackson`
- `@WebMvcTest` não existe em Spring Boot 4.x — usar `MockMvcBuilders.standaloneSetup()` com `@ExtendWith(MockitoExtension.class)`
- `JdbcTemplate.query()` tem sobrecarga ambígua com lambda — usar `(rs, i) ->` explicitamente como RowMapper
- Schema DDL em `src/main/resources/db/schema.sql` — deve ser aplicado manualmente antes da primeira ingestão (sem Flyway automático)

## Ownership

Mantenedor: vinicius-ssantos
