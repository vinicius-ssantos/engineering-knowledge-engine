## 1. Protótipo isolado
- [x] Validar contrato Spring AI/Ollama e dimensões de embedding reais (PR #10, reaproveitado de KE-M0).
- [x] Reproduzir experimento preliminar de recuperação vetorial/lexical/RRF em memória (PR #17).
- [ ] Introduzir pgvector como armazenamento vetorial do protótipo (schema, índice, upsert idempotente).
- [ ] Implementar pipeline de ingestão reproduzível (snapshot → chunk → embedding → upsert) sobre o corpus autorizado.
- [ ] Implementar recuperação de documentação autorizada via Spring AI + pgvector, com testes de integração automatizados.
- [ ] Medir RAM/VRAM de ingestão e consulta em host com Ollama local e registrar evidência ligada ao SHA — **bloqueado**: sem host com Ollama/GPU acessível a esta sessão.
- [ ] Medir latência fria/quente de consulta ponta a ponta (serviço + pgvector) e registrar evidência — **bloqueado** pela mesma dependência de hardware.
- [ ] Confirmar que o protótipo permanece isolado, sem integração operacional com consumidores existentes.
