## 1. Utilitários
- [x] `FiltroSegredos`: 8 padrões regex, `aplicar(String)→Resultado`, `temSegredo(String)→boolean`
- [x] `FiltroSegredosTest`: 9 testes unitários offline — todos passam

## 2. Recuperação híbrida (M2)
- [x] `ServicoRecuperacaoHibrida` (@Profile recuperacao-pgvector): lexical FTS + vetorial + RRF, `buscar(consulta, repo, modo, kRrf, limite)`
- [x] `ServicoRecuperacaoHibridaTest`: 4 testes RRF offline passam; 1 integração guarda KE_M1_DSN (skipped)

## 3. API de contexto (M3)
- [x] `ContextoApiController` (@Profile contexto-api): POST `/api/contexto`, auth fail-closed, exclusão segredos, limite egress, auditoria via log
- [x] `ContextoApiControllerTest`: 6 testes MockMvc — auth negada, segredo removido, resposta OK, hash sem cleartext

## 4. Integração opt-in (M4)
- [x] `IntegracaoOptinService` (@Profile integracao-optin): fallback silencioso, dedup por caminho
- [x] `IntegracaoOptinServiceTest`: 5 testes — opt-in desabilitado, habilitado, fallback, dedup, ordem

## 5. Gate de qualificação (M0)
- [x] `QualificacaoRunner` (@Profile qualificacao): lê benchmark JSONs, verifica thresholds, imprime GO/NO-GO
- [x] `QualificacaoRunnerTest`: 4 testes com benchmark reais — decisão GO, check M5 PASS, recursos PASS, sem bloqueadores

## 6. Configuração
- [x] `pom.xml`: adiciona `spring-boot-starter-web`
- [x] `application-contexto-api.properties`: `spring.main.web-application-type=servlet`

## 7. CI
- [x] BUILD SUCCESS: 49 run, 0 fail, 6 skipped (integração sem KE_M1_DSN/Ollama)
