## 1. Componentes
- [x] Implementar `ChunkadorTexto.java`: janela deslizante, parâmetros configuráveis, sem dependência de Spring.
- [x] Implementar `IngestaoCorpusRunner.java`: lê `inventario-corpus.json`, chama `ChunkadorTexto`, insere via `ServicoIngestao`.

## 2. Testes
- [x] `ChunkadorTextoTest.java`: 8 testes unitários (janela, texto vazio, texto menor que janela, maxChars, linhas numeradas).
- [ ] `IngestaoCorpusRunnerTest.java`: teste de integração com pgvector real (skipped sem `KE_M1_DSN`).

## 3. Validação
- [ ] Confirmar que o runner insere os mesmos 241 chunks que `ingerir_m1.py` produziria para o corpus de 75 documentos.
- [x] Confirmar isolamento: aplicação inicia sem `@Profile("ingestao-corpus")` sem erro (20/20 testes Java passam).
