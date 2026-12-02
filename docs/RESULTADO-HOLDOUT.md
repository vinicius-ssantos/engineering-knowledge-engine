# Resultado da avaliação separada

Execução de 02/12/2026 no snapshot congelado em 97512d67c46547a9d027be559cdfcbbf5a50bbe5, consultas SHA-256 e117a86c9665b31ee964e7bbf57341da20a6389d423f359a801ae6b8372e12ad. Configurações de ranking preservadas, 75 documentos, 240 chunks, 50 consultas novas.

| Estratégia | Hit@10 | MRR |
|---|---:|---:|
| BM25 | 29/50 (58%) | 0,4393 |
| Vetorial | 46/50 (92%) | 0,6348 |
| RRF | 37/50 (74%) | 0,5068 |

P95 local 263,781 ms; indexação 17,991 s; tempo total 30,037 s. Scan pré-embedding aprovado. Resultado bruto em benchmark/resultado-holdout.json.

## Decisão provisória
A busca vetorial supera BM25 em 34 pontos percentuais e RRF em 18 pontos nesta amostra; repetir em avaliação independente antes de escolher configuração operacional. Não ajustar parâmetros com base nesta amostra e continuar a chamá-la holdout. O conjunto possui 25 fontes distintas, pares correlacionados, um rótulo por consulta, sem revisão semântica independente. Não demonstra recall exaustivo por chunk, ganhos de produtividade, isolamento multiusuário ou SLA completo. A comparação MCP remota permanece bloqueada pela confirmação content_trust; não imputar zero acertos.

A validação CI verifica integridade de artefatos e métricas, não reproduz o corpus privado nem aprova a semântica dos rótulos. A validação local dos intervalos e hashes usa snapshots imutáveis. KE-M0 permanece aberto até revisão independente por agente, segurança, recursos e decisão automatizável com evidências.
