## Why
O protótipo KE-M1 em Spring Boot/Spring AI (`ServicoIngestao`, `ServicoRecuperacao`) tem os componentes de embedding e consulta mas não tem um runner de ingestão de corpus equivalente ao `scripts/ingerir_m1.py`. Para que a implementação Java seja autossuficiente — e possa eventualmente substituir o script Python em produção — é necessário um pipeline completo: leitura de inventário → chunking → embedding → upsert.

## What Changes
- `ChunkadorTexto.java` — componente de chunking com janela deslizante configurável (padrão: 1400 chars, sobreposição 200 chars), compatível com o schema `fonte_chunk`.
- `IngestaoCorpusRunner.java` — `CommandLineRunner` atrás de `@Profile("ingestao-corpus")` que lê `benchmark/inventario-corpus.json`, faz chunking de cada documento e insere via `ServicoIngestao`.
- Testes unitários do chunker (sem banco).
- Teste de integração ponta a ponta (skipped sem `KE_M1_DSN`).

## Impact
Escopo: protótipo isolado. Ativado exclusivamente via `@Profile("ingestao-corpus")`; não afeta o contexto padrão da aplicação. Depende de `ServicoIngestao` e `ConfiguracaoPgVector` já implementados em KE-M1. Requer `KE_M1_DSN` para execução real; testes de integração são skipped sem ela.
