## 1. TextChunker
- [ ] Adicionar campo `overlapChars` ao construtor de `TextChunker`; padrão 300.
- [ ] Ajustar `MAX_CHARS_DEFAULT` para 2000 e adicionar `OVERLAP_DEFAULT = 300`.
- [ ] Implementar lógica de sobreposição: ao iniciar novo chunk, incluir últimas N linhas do chunk anterior até `overlapChars` chars.
- [ ] Garantir que `startLine`/`endLine` reflitam as linhas reais do arquivo (sobreposição não muda a janela de linhas declarada).
- [ ] Expor `@Value("${ke.chunk-size:2000}")` e `@Value("${ke.chunk-overlap:300}")` em `CorpusIngestionRunner` e passar ao `TextChunker`.

## 2. Testes
- [ ] Atualizar `TextChunkerTest`: testar overlap=0 (comportamento atual), overlap=300 com arquivo de 3 chunks, garantir que conteúdo sobrepostoo aparece em chunks adjacentes.
- [ ] Teste de regressão: arquivo com uma única linha maior que maxChars ainda é truncado sem NPE.

## 3. Re-ingestão
- [ ] Documentar em `KNOWLEDGE.md` / `README.md` o procedimento: `TRUNCATE fonte_chunk` antes de re-ingestão após mudança de parâmetros.
- [ ] Executar re-ingestão local e registrar evidência (contagem de chunks nova > 296 anterior).
