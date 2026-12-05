## 1. Protótipo isolado
- [x] Validar contrato Spring AI/Ollama e dimensões de embedding reais (PR #10, reaproveitado de KE-M0).
- [x] Reproduzir experimento preliminar de recuperação vetorial/lexical/RRF em memória (PR #17).
- [x] Disponibilizar pgvector 0.8.7 em container isolado (`ke-m1-pgvector`, PostgreSQL 17, somente 127.0.0.1:55432, sem tocar em serviços compartilhados), em 05/12/2026.
- [x] Introduzir pgvector como armazenamento vetorial do protótipo: schema `src/main/resources/db/m1-schema.sql` (tabela `fonte_chunk`, chave única por repositório/commit/caminho/linhas, índice HNSW cosseno, vetor 1024) aplicado no container e upsert verificado como idempotente (05/12/2026).
- [x] Implementar pipeline de ingestão reproduzível (snapshot → chunk → embedding → upsert) sobre o corpus de 75 documentos: `scripts/ingerir_m1.py`, 241 chunks, em 05/12/2026.
- [x] Implementar recuperação sobre pgvector com testes de integração: `scripts/recuperar_m1.py` e `tests/test_m1_integracao.py` (5/5 aprovados). Ressalva: implementação em Python, não em Spring Boot/Spring AI como descrito na proposta.
- [x] Medir latência fria/quente de consulta e variação de RAM/GPU na máquina de desenvolvimento: `benchmark/recursos-m1-pgvector-2026-12-05.json` (p95 quente 248 ms; RAM -77 MB; GPU +11 MiB). Ressalva: amostra única, sem medição de pico durante a ingestão.
- [x] Refazer a implementação do protótipo em Spring Boot/Spring AI: `ServicoIngestao.java` e `ServicoRecuperacao.java` usam JdbcTemplate + SondaEmbedding contra a tabela `fonte_chunk` (pgvector); ativados exclusivamente via `@Profile("recuperacao-pgvector")`.
- [x] Confirmar que o protótipo permanece isolado: sem API exposta, sem beans ativos fora do perfil `recuperacao-pgvector`, sem consumidores referenciando os novos serviços.
