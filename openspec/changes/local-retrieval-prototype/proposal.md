## Why
KE-M0 produziu um experimento preliminar de recuperação vetorial em memória (PR #17), mas sem pgvector, sem ingestão reproduzível persistida e sem medições formais de RAM/VRAM/latência exigidas pela issue KE-M1. É necessário qualificar um protótipo isolado antes de avançar para indexação incremental (KE-M2).

## What Changes
- Isolar um serviço de protótipo Spring Boot/Spring AI com Ollama local (Qwen3 Embedding 0.6B) e pgvector como armazenamento vetorial.
- Definir pipeline de ingestão reproduzível (snapshot → chunk → embedding → upsert) sobre o corpus autorizado do piloto.
- Expor recuperação de documentação autorizada com testes de integração.
- Medir RAM/VRAM/latência de ingestão e consulta, e registrar evidências ligadas ao SHA.
- Não integrar operacionalmente a nenhum consumidor; escopo isolado ao protótipo.

## Impact
Escopo: serviço experimental isolado, sem exposição pública. Depende da qualificação técnica de KE-M0 (status atual: NO_GO, revisão semântica e qualificação de recursos pendentes — ver `openspec/changes/bootstrap-knowledge-engine`). Execução de embeddings reais via Ollama e medições de RAM/VRAM exigem hardware (GPU/Ollama local) não disponível neste ambiente de execução; essas tarefas ficam marcadas como bloqueadas até que um host com Ollama esteja acessível à sessão.
