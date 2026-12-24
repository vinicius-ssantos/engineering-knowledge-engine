# Engineering Knowledge Engine

> **Estado:** v1 experimental, adoção adiada. Ver [o fechamento](docs/FECHAMENTO-V1.md).

Motor Java de recuperação de conhecimento de engenharia. A KE-M11 entrega a primeira fronteira operacional opt-in; **não equivale a autorização de produção**. Os resultados M5 (Recall@10 vetorial 0,92; p95 264 ms) e M6 pertencem ao corpus e implementação históricos. Não são métricas da API v1.

- [Roadmap](docs/ROADMAP.md), [governança](AGENTS.md), [contrato v1](docs/CONTRATO-PRODUTO-KE-V1.md) e [política M11](benchmark/politica-ke-m11.json).
- [Runbook de piloto](docs/OPERACAO-KE-M11.md).

## Piloto local isolado

JDK 21, Docker com PostgreSQL 17/pgvector 0.8.7 e Ollama loopback com modelo e digest da política M11, previamente disponíveis e autorizados.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\mvnw.cmd -B -ntp verify
.\scripts\ke-m11-pilot.ps1
```

O piloto usa banco descartável próprio, credenciais efêmeras e snapshot Git explícito. Não altera serviços compartilhados, não instala modelos e não chama provedores pagos. A API v1 exige grant de serviço válido, repositório, SHA e geração. A rota histórica `/api/contexto` nega acesso; fallback não contorna negação. Não exponha o piloto em interfaces externas.

## Contexto por tarefa

`POST /api/v1/tarefa/contexto` monta um pacote de evidências para uma tarefa (`BUG`, `FEATURE`, `REVIEW`, `IMPACTO`, `TESTE`). Fica desligado por padrão; ligue com `ke.v1.tarefa.enabled=true`. Usa o mesmo grant da API v1. Campos: `schemaVersion` (1), `tarefaRef`, `tipo`, `objetivo`, `repositorio`, `commitSha`, `geracao`, e opcionalmente `modo`, `categoriasObrigatorias`, `maxBytes` e `prazoMs`. O pacote não é ordem de execução e não prova suficiência além das categorias exigidas.

## Validações

`mvnw verify` executa testes locais; os testes de integração PostgreSQL reais exigem `KE_V1_TEST_DSN`, `KE_V1_TEST_USER` e `KE_V1_TEST_PASSWORD` de um banco **descartável** `ke_m11_fixture`. O CI usa serviço isolado. Consulte o runbook para os limites e evidências. A qualificação histórica não deve ser usada como gate atual.

## Adaptador MCP (desligado por padrão)

`--ke.v1.mcp.enabled=true` junto com `--ke.v1.tarefa.enabled=true` expõe `POST /mcp` com a tool `get_task_context` (`tipo`, `objetivo`, `tarefaRef`, `maxBytes`, padrão 20000). Repositório, commit e geração vêm da concessão da credencial Bearer. O modo de busca é do operador (`ke.v1.mcp.modo`, padrão `hibrida`). Requisições com `Origin` são recusadas. Ver [o plano de integração](docs/PLANO-INTEGRACAO-GATEWAY.md).
