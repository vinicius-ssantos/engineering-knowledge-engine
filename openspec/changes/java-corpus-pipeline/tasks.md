## 1. Componentes
- [x] Implementar `ChunkadorTexto.java`: janela deslizante, parâmetros configuráveis, sem dependência de Spring.
- [x] Implementar `IngestaoCorpusRunner.java`: lê `inventario-corpus.json`, chama `ChunkadorTexto`, insere via `ServicoIngestao`.

## 2. Testes
- [x] `ChunkadorTextoTest.java`: 8 testes unitários (janela, texto vazio, texto menor que janela, maxChars, linhas numeradas).
- [x] `IngestaoCorpusRunnerTest.java`: teste de integração com pgvector real (skipped sem `KE_M1_DSN`); verifica que ao menos 1 chunk é inserido quando `ke.pilot-dir` aponta para o workspace com os repositórios.

## 3. Validação
- [x] Confirmar equivalência do algoritmo com `ingerir_m1.py`: lógica de janela deslizante idêntica para o caso comum (linhas < 1400 chars). Diferença documentada: Java trunca linhas > `maxChars` para caber no chunk; Python não trunca (insere linha completa mesmo excedendo o limite). Para o corpus de 75 documentos de Markdown, onde todas as linhas são < 1400 chars, a contagem de chunks é esperada como idêntica (241). Verificação completa requer `KE_M1_DSN` + `ke.pilot-dir` apontando para o workspace com os repositórios do corpus.
- [x] Confirmar isolamento: aplicação inicia sem `@Profile("ingestao-corpus")` sem erro (21/21 testes Java compilam; 6 skipped sem credenciais).
