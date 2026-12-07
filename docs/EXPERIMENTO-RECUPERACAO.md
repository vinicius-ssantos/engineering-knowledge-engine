# Experimento de recuperação local — 02/12/2026

## Escopo e reprodução
Snapshots imutáveis em benchmark/snapshots.json. 75 blobs regulares selecionados (49 ADRs, 18 especificações, 8 contratos), 267.115 bytes, 240 chunks de até 1.400 caracteres. Gitleaks 8.30.1 executado antes de qualquer embedding sobre esses blobs materializados temporariamente, sem exceções por comentários; exit 0. Nenhum texto ou vetor publicado. A classificação é por caminho, não por status normativo. Scan não garante ausência absoluta de segredos.

O script histórico `scripts/benchmark_vetorial_dev.py` não existe no HEAD atual; sua substituição e validação são necessárias para reproduzir este experimento. Ele recusava divergência de HEAD, excedentes de corpus e lotes, scan não aprovado, modelo divergente, outro modelo em uso, contexto incompatível, RAM disponível abaixo de 4 GiB e vetores inválidos. Usava somente loopback, Qwen3 Embedding 0.6B, contexto 2.048, truncate=false, lotes de até quatro, expiração 30 s, sem persistência de vetores. O script experimental Python usava a API Ollama diretamente para medir ranking; o contrato Java/Spring AI foi validado na PR #10. Não era implementação do motor Java.

## Resultado
| Estratégia | Acertos no Top 10 (50 consultas) | MRR |
|---|---:|---:|
| BM25 | 34 (68%) | 0,5894 |
| Vetorial, máximo cosseno por arquivo | 50 (100%) | 0,8765 |
| RRF k=60, rankings completos | 43 (86%) | 0,6779 |

Indexação em memória (embeddings): 22,382 s. Tempo total: 32,872 s. P95 de consulta incluindo chamada de embedding e rankings locais: 226,439 ms. Não inclui HTTP externo, banco, autenticação, MCP, geração ou validação de fonte. Dados brutos: benchmark/resultado-vetorial-dev.json. Resultado BM25 reproduz 34 acertos e MRR do baseline anterior.

## Interpretação e próximos testes
Vetorial +32 pontos percentuais contra BM25 e +14 pontos contra RRF. Não modificar pesos com base no holdout. Comparar RRF top-k, pesos e vetorial no conjunto de desenvolvimento, congelar configurações antes da avaliação independente. A amostra foi derivada de títulos e responsabilidades; um rótulo por consulta, não exaustivo; máximo por arquivo pode favorecer documentos longos. Não alegar recall completo nem redução real de tokens/tempo de agentes. O p95 não prova SLA ponta a ponta. Sem medida de RAM incremental, impacto no CI ou concorrência.

## Pendências
Conjunto independente com rótulos por caminho/linhas (autoria/revisão por agente, sem gate humano), baseline remoto com mesmo escopo e snapshots ou registro de não comparabilidade, status documental, testes negativos de segurança, orçamento de recursos, decisão automatizável de M0. M0 aberto, M1 ainda não qualificado. Não houve alteração de serviços compartilhados nem deploy.
