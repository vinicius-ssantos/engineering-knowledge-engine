# java-only-migration

## Problema

O projeto usa Python para os scripts operacionais (ingestão, recuperação híbrida, API de contexto, integração opt-in, gate de qualificação). Java já existe como protótipo de pgvector, mas não cobre o pipeline completo.

## Objetivo

Implementar em Java todos os componentes operacionais, tornando o Python dispensável para execução em produção. Os scripts Python permanecem como referência de benchmark.

## Componentes

| Componente Java | Equivalente Python | Perfil Spring |
|----------------|--------------------|---------------|
| `FiltroSegredos` | `PADROES_SEGREDO` em `recuperar_m3_api.py` | utilitário (sem perfil) |
| `ServicoRecuperacaoHibrida` | `rrf_fusion` + `recuperacao_lexical` + `recuperacao_vetorial` | `recuperacao-pgvector` |
| `ContextoApiController` | `consultar()` em `recuperar_m3_api.py` | `contexto-api` |
| `IntegracaoOptinService` | `integrar()` em `integrar_m4_optin.py` | `integracao-optin` |
| `QualificacaoRunner` | `qualificar_m0.py` | `qualificacao` |

## Uso pós-migração

```bash
# API de contexto (precisa de Ollama + pgvector)
./mvnw spring-boot:run -Dspring-boot.run.profiles=recuperacao-pgvector,contexto-api

# Gate de qualificação
./mvnw spring-boot:run -Dspring-boot.run.profiles=qualificacao
```
