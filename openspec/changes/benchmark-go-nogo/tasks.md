## 1. Holdout e protocolo
- [ ] Fixar holdout independente (rótulos por caminho/linhas) revisado por agente distinto do que ajustou os algoritmos — **bloqueado**: depende de KE-M4 qualificado.
- [ ] Resolver a limitação de comparabilidade do MCP remoto (hoje BLOCKED por content_trust) ou registrar formalmente a não comparabilidade no holdout final.

## 2. Medição
- [ ] Medir Recall@10, MRR e sucesso de tarefas para as quatro estratégias no mesmo holdout.
- [ ] Medir chamadas, tokens líquidos e latência p95 fria/quente.
- [ ] Medir RAM/VRAM incremental e impacto em CI.
- [ ] Verificar 100% das referências e zero resultados não autorizados/revogados nas respostas do holdout.

## 3. Decisão
- [ ] Aplicar as metas de `docs/BENCHMARK.md` e calcular a decisão (GO vetorial/híbrido, adoção de lexical, ou NO_GO) de forma determinística e reprodutível a partir das métricas coletadas.
- [ ] Publicar relatório de decisão ligado ao SHA, com justificativa e dados brutos.
- [ ] Caso a evidência seja insuficiente, registrar NO_GO explicitamente — nunca GO por ausência de dados.
