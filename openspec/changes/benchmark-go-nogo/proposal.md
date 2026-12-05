## Why
Os experimentos preliminares (KE-M0/KE-M1) usaram um conjunto de desenvolvimento, não um holdout independente, e nunca compararam o MCP remoto no mesmo escopo (chamadas remotas foram BLOCKED por content_trust). É preciso uma comparação formal, com holdout fixado, entre MCP remoto, lexical local, vetorial e híbrido antes de qualquer decisão de adoção.

## What Changes
- Fixar holdout independente (rótulos por caminho/linhas, revisado por agente distinto do que ajustou os algoritmos) antes de qualquer medição final.
- Medir, no mesmo corpus e holdout, as quatro estratégias: MCP remoto, lexical local, vetorial e híbrido.
- Coletar métricas de `docs/BENCHMARK.md`: Recall@10, MRR, sucesso de tarefas, chamadas, tokens líquidos, latência p95 fria/quente, RAM/VRAM incremental, impacto em CI, isolamento de segredos/segurança.
- Aplicar as metas documentadas (Recall@10 ≥85%; ganho híbrido ≥10 p.p. sobre lexical ou equivalente em tarefas; chamadas −40%; tokens líquidos −25%; sem regressão de sucesso; p95 quente ≤2s; RAM incremental ≤4 GiB; impacto CI ≤5%; referências 100% verificáveis; zero resultados não autorizados/revogados).
- Decidir automaticamente: GO (híbrido/vetorial) apenas se as metas forem atingidas com evidência; adotar lexical se o híbrido não justificar o custo adicional; NO_GO caso nenhuma meta relevante seja atingida ou evidência seja insuficiente.

## Impact
Depende da qualificação completa de KE-M4 (integração opt-in funcionando ponta a ponta). A decisão é automatizável e determinística, sem gate humano obrigatório — mas também sem fabricação de evidência: na ausência de medição real (MCP remoto comparável, hardware de embeddings, CI real), a decisão permanece NO_GO por insuficiência de evidência, nunca GO por omissão.
