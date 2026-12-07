## 1. ContextApiControllerTest
- [ ] Teste: POST com `query` ausente no body → não lança NPE, retorna 200 ou 403 graciosamente.
- [ ] Teste: egress truncation — montar `retrievalService` mock retornando 20 chunks de 3000 bytes cada (60KB > 50KB), verificar `truncatedByEgress=true` e `chunks.size() < 20`.
- [ ] Teste: `mode="vetorial"` no body é aceito (mapeado para enum `VECTOR`).

## 2. HybridRetrievalServiceTest
- [ ] Teste: `search()` com `limit=0` lança `IllegalArgumentException`.
- [ ] Teste: `search()` com `limit=21` lança `IllegalArgumentException`.
- [ ] Teste: `rrfFusion()` com listas vazias retorna mapa vazio.
- [ ] Teste: `rrfFusion()` com um item apenas em um dos rankings retorna score correto `1/(k+1)`.

## 3. QualificationRunnerTest
- [ ] Teste: `checkM5()` com arquivo `decisao-m5.json` ausente → `checks["decision_m5"] = "NOT_FOUND"`, bloqueador adicionado.
- [ ] Teste: `checkM5()` com JSON corrompido (`{}`) → `checks["decision_m5"] = "FAIL_DECISAO_"`, bloqueador adicionado.
- [ ] Teste: recall abaixo de 0.80 → `checks["decision_m5"] = "FAIL_RECALL_..."`.
- [ ] Teste: `checkResources()` sem arquivo `medicao-recursos*.json` → NOT_FOUND.

## 4. RetrievalServiceTest
- [ ] Criar `RetrievalServiceTest` com mock de `JdbcTemplate` e `EmbeddingProbe`.
- [ ] Teste: `search()` com `limit=0` lança exceção.
- [ ] Teste: `search()` com limite válido delega para `JdbcTemplate` e retorna lista.

## 5. Evidência
- [ ] `mvnw test` com todos os novos testes: BUILD SUCCESS, contagem ≥ 65 run, 0 fail.
