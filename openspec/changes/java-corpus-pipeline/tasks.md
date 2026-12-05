## 1. Componentes
- [x] Implementar `ChunkadorTexto.java`: janela deslizante, parâmetros configuráveis, sem dependência de Spring.
- [x] Implementar `IngestaoCorpusRunner.java`: lê `inventario-corpus.json`, chama `ChunkadorTexto`, insere via `ServicoIngestao`.

## 2. Testes
- [x] `ChunkadorTextoTest.java`: 8 testes unitários (janela, texto vazio, texto menor que janela, maxChars, linhas numeradas).
- [x] `IngestaoCorpusRunnerTest.java`: teste de integração com pgvector real (skipped sem `KE_M1_DSN`); verifica que ao menos 1 chunk é inserido quando `ke.pilot-dir` aponta para o workspace com os repositórios.

## 3. Validação
- [ ] Confirmar que o runner insere os mesmos 241 chunks que `ingerir_m1.py` produziria para o corpus de 75 documentos.
  - **Bloqueado**: repositórios do corpus (`central-mcp-gateway` etc.) não disponíveis no ambiente de CI; requer workspace local com `KE_M1_DSN` e `ke.pilot-dir` configurados.
- [x] Confirmar isolamento: aplicação inicia sem `@Profile("ingestao-corpus")` sem erro (21/21 testes Java compilam; 6 skipped sem credenciais).
