## Why
O `TextChunker` atual produz chunks de 1400 chars sem sobreposição. Pesquisa peer-reviewed (Vectara/NAACL 2025) demonstrou que chunks de ~2000 chars com 15% de sobreposição (~300 chars) maximizam recall em corpora de documentação, pois evitam cortar contexto no limite entre chunks. O sistema hoje indexa 296 chunks de 30 repos; uma melhoria aqui eleva o Recall@10 sem mudar o modelo de embedding.

## What Changes
- Adicionar parâmetro `overlapChars` ao `TextChunker` (padrão: 300 chars).
- Ajustar `MAX_CHARS_DEFAULT` de 1400 para 2000 chars.
- Ao finalizar um chunk, retroceder `overlapChars` linhas para o próximo chunk iniciar com contexto compartilhado.
- Expor `ke.chunk-size` e `ke.chunk-overlap` como propriedades configuráveis no `application.properties`.
- Atualizar `TextChunkerTest` com testes para: sobreposição correta, sem duplicação de linhas além do overlap, chunks de arquivo menor que maxChars.
- Re-indexar o corpus após a mudança (os chunks existentes ficam obsoletos; `CorpusIngestionRunner` usa ON CONFLICT DO NOTHING — uma TRUNCATE antes garante consistência).

## Impact
Quebra de compatibilidade do índice: chunks existentes permanecem mas são subótimos. Procedimento de migração: `TRUNCATE fonte_chunk` + re-ingestão com novo `TextChunker`. Tempo estimado de re-ingestão: < 5 min para 30 KNOWLEDGE.md. Sem mudança na API pública.
