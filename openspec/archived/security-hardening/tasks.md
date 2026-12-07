## 1. SEC-1: filtro de repositório em searchVector
- [ ] Em `HybridRetrievalService.searchVector()`, mover o filtro `WHERE repositorio = ? AND modelo_digest = ?` para antes do `ORDER BY`.
- [ ] SQL final: `SELECT DISTINCT caminho FROM fonte_chunk WHERE repositorio = ? AND modelo_digest = ? ORDER BY embedding <=> ?::vector LIMIT 1000`.
- [ ] Adicionar teste: `searchVector` com dois repos no índice retorna apenas paths do repo solicitado.

## 2. SEC-2: validação de token opcional
- [ ] Injetar `@Value("${ke.auth.tokens:}") List<String> allowedTokens` em `ContextApiController`.
- [ ] Se lista não-vazia, extrair `X-KE-Token` do header e validar; se ausente ou inválido, retornar 403.
- [ ] Se lista vazia (default), comportamento atual preservado.
- [ ] Teste: token correto → 200; token errado → 403; lista vazia → sem mudança de comportamento.

## 3. Rate limiting
- [ ] Adicionar dependência `com.github.bucket4j:bucket4j-core` ao `pom.xml`.
- [ ] Criar `RateLimiter` bean com `@Value("${ke.rate-limit.requests-per-minute:60}")`.
- [ ] Interceptar `POST /api/contexto`: se bucket vazio → 429 com header `Retry-After`.
- [ ] Teste: simular > 60 requisições, confirmar 429 na 61ª.

## 4. Configurabilidade
- [ ] Substituir `private static final int MAX_RESULTADO = 10` por `@Value("${ke.api.max-results:10}")`.
- [ ] Substituir `private static final int MAX_BYTES_EGRESS = 50_000` por `@Value("${ke.api.max-bytes-egress:50000}")`.

## 5. Correção QualificationRunner
- [ ] Em `checkResources()`, usar `try (var files = Files.list(...))` para fechar o stream.

## 6. Evidência
- [ ] Ligar os testes SEC-1 e SEC-2 ao commit antes de marcar como concluído.
