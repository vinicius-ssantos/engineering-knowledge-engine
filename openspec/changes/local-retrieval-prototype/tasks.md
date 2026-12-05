## 1. Protótipo isolado
- [x] Validar contrato Spring AI/Ollama e dimensões de embedding reais (PR #10, reaproveitado de KE-M0).
- [x] Reproduzir experimento preliminar de recuperação vetorial/lexical/RRF em memória (PR #17).
- [x] Disponibilizar pgvector 0.8.7 em container isolado (`ke-m1-pgvector`, PostgreSQL 17, somente 127.0.0.1:55432, sem tocar em serviços compartilhados), em 05/12/2026.
- [x] Introduzir pgvector como armazenamento vetorial do protótipo: schema `src/main/resources/db/m1-schema.sql` (tabela `fonte_chunk`, chave única por repositório/commit/caminho/linhas, índice HNSW cosseno, vetor 1024) aplicado no container e upsert verificado como idempotente (05/12/2026).
- [ ] Implementar pipeline de ingestão reproduzível (snapshot → chunk → embedding → upsert) sobre o corpus autorizado.
- [ ] Implementar recuperação de documentação autorizada via Spring AI + pgvector, com testes de integração automatizados.
- [ ] Medir RAM/VRAM de ingestão e consulta em host com Ollama local e registrar evidência ligada ao SHA — **bloqueado**: sem host com Ollama/GPU acessível a esta sessão.
- [ ] Medir latência fria/quente de consulta ponta a ponta (serviço + pgvector) e registrar evidência — **bloqueado** pela mesma dependência de hardware.
- [ ] Confirmar que o protótipo permanece isolado, sem integração operacional com consumidores existentes.
