# Conferência de rótulos do holdout — 05/12/2026

## Escopo e método
Conferência realizada nesta sessão, em passagem separada da redação do conjunto. Esta sessão não comprova independência do produtor (o autor original do conjunto e esta conferência compartilham o mesmo modelo/família). O gate Python histórico `scripts/qualificar_m0.py` não existe no HEAD atual; o gate Java mantém a proveniência como NOT_PROVEN. Os quatro repositórios piloto foram clonados nesta sessão nos commits exatos fixados em `benchmark/snapshots.json` (verificado por `git rev-parse HEAD` em cada clone):

| Repositório | SHA fixado | Confirmado |
|---|---|---|
| central-mcp-gateway | `3900ffcaa5470c1a3fbe25b3c700c48281f71fb3` | sim |
| mcp-dev-workspace | `0fcb12ccf84825646d1785f02333bcad719bb85c` | sim |
| mcp-code-runtime | `af99576d63ba40c232a9f04f4f019f8e466b28a4` | sim |
| agentic-engineering-standard | `4cbe39cda8af9505c59ae276b920b95a74e4c495` | sim |

`benchmark/consultas-holdout.json` SHA-256 `e117a86c9665b31ee964e7bbf57341da20a6389d423f359a801ae6b8372e12ad`, igual ao hash já registrado em `docs/RESULTADO-HOLDOUT.md`: nenhuma alteração ao arquivo congelado.

Para cada uma das 50 consultas (H01–H50), o trecho exato `path[start:end]` foi extraído do snapshot pinado e comparado manualmente com a pergunta.

## Resultado
50/50 rótulos confirmados: em cada caso o intervalo de linhas citado contém a resposta direta da consulta correspondente, sem necessidade de contexto adicional fora do intervalo. Nenhum rótulo incorreto, nenhuma consulta ambígua ou mal formada, nenhum vazamento de conteúdo fora do escopo dos quatro repositórios piloto. Os pares pt-BR/en sobre a mesma fonte (H01/H02, H03/H04, ..., H49/H50) permanecem semanticamente equivalentes entre si.

## Limitações desta revisão
- Verifica correção do rótulo (o intervalo responde à pergunta), não cobertura exaustiva nem ausência de outros trechos igualmente válidos no corpus — o próprio protocolo já declara "um rótulo por consulta, não exaustivo".
- Não reexecuta BM25/vetorial/RRF; os números em `docs/RESULTADO-HOLDOUT.md` não são alterados por esta revisão.
- Não cobre a tarefa pendente de "ampliar para rótulos múltiplos e tarefas multirrepositório" citada na issue KE-M0 (#1): isso exige desenhar novas consultas que exijam combinar informação de mais de um repositório/rótulo, o que está fora do escopo de uma revisão do conjunto já congelado (alterá-lo invalidaria o holdout atual) e deve ser tratado como um holdout adicional e separado antes de KE-M5.

## Conclusão
A conferência dos 50 rótulos não encontrou discrepâncias, mas não substitui a revisão independente exigida pelo gate. KE-M0 segue NO_GO porque restam: revisão por agente com produtor verificável, qualificação de recursos (RAM/VRAM incremental, impacto CI — bloqueada por falta de host com Ollama/GPU nesta sessão) e a extensão multirrepositório/multirrótulo mencionada acima. Nenhum serviço compartilhado foi alterado; nenhuma credencial ou segredo foi exposto durante a clonagem read-only dos quatro repositórios piloto.
