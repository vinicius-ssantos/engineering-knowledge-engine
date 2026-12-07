# Qualificação experimental de embeddings — 02/12/2026

## Evidências reais

- Download retomado via API local do Ollama, com sucesso em 106,38 s na segunda tentativa, digest verificado pelo Ollama e presença confirmada em /api/tags.
- Modelo: qwen3-embedding:0.6b; digest ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d; 639.150.858 bytes.
- Onze consultas sintéticas por cenário, nenhuma informação privada enviada. Embeddings de 1.024 dimensões finitas e norma 1,0 em ambas as amostras.
- Teste real Spring AI (KE_LIVE_OLLAMA=true): BUILD SUCCESS, 3 testes aprovados, zero falhas, zero erros, zero ignorados. Após implementação de SondaEmbedding com numCtx=2048 e truncate=false, segundo verify: BUILD SUCCESS (10,193 s), mesmos 3/3 testes. Contrato HTTP sintético verifica envio de num_ctx, truncate, modelo e decodificação do vetor.

| Métrica | Contexto padrão (32.768, observado em /api/ps após o teste) | Contexto explicitamente limitado (2.048) |
|---|---:|---:|
| Primeira consulta fria (ms) | 22.766,084 | 2.596,311 |
| Mediana aquecida (ms) | 237,916 | 123,9375 |
| p95 aquecido (ms) | 3.049,186 | 142,864 |
| VRAM alocada ao modelo, bytes reportados pelo Ollama | 5.776.426.925 | 2.127.382.445 |
| VRAM livre após a amostra, MiB | 1.018 | 4.524 |

Dados brutos: benchmark/sonda-ollama.json e benchmark/sonda-ollama-2048.json. A sonda histórica `scripts/sonda_ollama.py`, com opção `--num-ctx 2048`, não existe no HEAD atual e precisa ser substituída para reproduzir esse experimento. O primeiro artefato não registra o campo de contexto, observado separadamente; a segunda sonda registra contexto solicitado e observado. O teste Java verifica o contrato do limite e a inferência real, não a distribuição de latência da API Java.

## Decisão técnica provisória

Limitar a sonda Java a 2.048 tokens de contexto e desabilitar truncamento silencioso. Manter keepAlive de 30 segundos; não modificar parâmetros globais do Ollama nem descarregar modelos de terceiros. O contexto de 2.048 é um candidato para chunks curtos; adequação a documentos longos e qualidade de recuperação ainda exigem teste. A redução observada de alocação de VRAM é aproximadamente 63%; mediana 48% menor. Amostras pequenas e sequenciais, caches e carga variável: não atribuir toda diferença causal exclusivamente ao contexto. P95 sintético abaixo da meta de 2 s não qualifica latência ponta a ponta. RAM incremental, impacto em CI, concorrência, chunks privados e isolamento não foram qualificados.

Não há RAG operacional, deploy, alteração de Gateway ou aprovação humana obrigatória. KE-M0 permanece aberto.
