## Why
Auditoria identificou 5 lacunas de teste com risco real de regressão silenciosa:

1. `ContextApiController`: `query=null` no body causa NPE em `retrieval.search()` (não testado).
2. `ContextApiController`: truncamento por egress (50KB) não tem cobertura — `limitEgress()` é código crítico sem teste.
3. `HybridRetrievalService`: validação de `limit < 1` e `limit > 20` existe em produção sem teste correspondente.
4. `QualificationRunner`: apenas happy-path testado; `checkM5` com arquivo ausente, JSON inválido e recall abaixo do threshold não têm cobertura.
5. `RetrievalService`: sem nenhum teste unitário.

## What Changes
- Adicionar casos de teste ausentes em `ContextApiControllerTest`, `HybridRetrievalServiceTest`, `QualificationRunnerTest`.
- Criar `RetrievalServiceTest` básico.
- Cobrir os branches de erro identificados, sem dependência de DB/Ollama (testes offline via mock).

## Impact
Apenas novos testes — zero mudança em código de produção. Aumenta a contagem de testes de 49 para ~65. Cobertura dos branches críticos de erro identificados na auditoria.
