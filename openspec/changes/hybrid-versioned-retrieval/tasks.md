## 1. Indexação incremental e procedência
- [ ] Implementar indexação incremental acionada por diffs de Git (commit novo, arquivo alterado/removido/renomeado) — **bloqueado**: depende do protótipo pgvector de KE-M1.
- [ ] Registrar procedência (commit, caminho, linhas) por chunk indexado.
- [ ] Implementar classificação documental (normativo/obsoleto/arquivado) e deduplicação de chunks equivalentes.
- [ ] Implementar invalidação de exclusões (arquivo removido) e revogação explícita de fontes.
- [ ] Implementar fusão RRF configurável entre lexical e vetorial como estratégia padrão.

## 2. Testes e comparação
- [ ] Testes automatizados: fonte alterada, fonte removida, fonte arquivada, fonte obsoleta.
- [ ] Comparação lexical/vetorial/híbrida sobre o índice incremental (não sobre snapshot estático único).
- [ ] Registrar evidência ligada ao SHA antes de qualificar KE-M2.
