## Why
Auditoria identificou dois vetores de segurança no código atual:

1. **SEC-1 — `HybridRetrievalService.searchVector`**: a query SQL de busca vetorial não aplica filtro de repositório antes do `ORDER BY embedding <=> ?::vector`, o que significa que o ranking vetorial é calculado sobre todos os repos antes do filtro na etapa `fetchChunks`. Embora `fetchChunks` refiltre por repo, o ranking RRF pode incluir caminhos de outros repos caso o `DISTINCT caminho` retorne caminhos duplicados entre repos, potencialmente vazando paths de repos não autorizados.

2. **SEC-2 — `ContextApiController.isAuthorized()`**: a autorização aceita qualquer string não-vazia como `identity`. Sem validação de token/bearer, qualquer cliente que conheça o escopo pode acessar o índice. Aceitável para uso local, mas deve ser endurecido antes de qualquer exposição em rede.

Além disso, não há rate limiting, o que permite varredura irrestrita do índice.

## What Changes
- **SEC-1**: adicionar `AND repositorio = ?` antes do `ORDER BY` em `searchVector`, garantindo que o ranking vetorial seja calculado apenas sobre chunks do repositório solicitado.
- **SEC-2**: adicionar suporte a `ke.auth.tokens` — lista de tokens permitidos em `X-KE-Token` header. Quando a lista está vazia, comportamento atual (qualquer identidade) é preservado para retrocompatibilidade. Quando não-vazia, `isAuthorized()` valida o token antes do escopo.
- **Rate limiting**: integrar Bucket4j (zero dependência extra — funciona sobre estruturas em memória) com `ke.rate-limit.requests-per-minute=60` por default.
- Expor `MAX_RESULTADO` e `MAX_BYTES_EGRESS` como `@Value` configuráveis.
- Corrigir `QualificationRunner.checkResources()`: fechar stream `Files.list()` com try-with-resources.

## Impact
SEC-1 e SEC-2 (modo sem tokens) são fixes de baixo risco, sem mudança de API. Rate limiting adiciona `429 Too Many Requests`. Adicionar `spring-bucket4j-starter` ao pom.xml.
