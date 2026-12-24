# M12: contexto por tarefa e escopo do v1

## Escopo de finalização

O operador pediu a finalização do projeto. O v1 fica delimitado ao M11 local e ao M12. Gateway e consumidor externo, M13 a M18 e as pesquisas ficam **ADIAR**: nada deles está implementado ou aprovado.

## Estado sobre `4b6b672d72aaeb6e95300ff6e72edc0e2554276f`

JDK 21, `mvn -B clean verify` com PostgreSQL/pgvector descartável: 83 testes, 0 falhas, 5 ignorados. `openspec validate --all --strict`: 22 de 22.

| Issue | Feito | Falta |
|---|---|---|
| #97 | Contrato v1 com cinco tipos, escopo e orçamento validados | exemplos por tipo, teste de compatibilidade entre versões |
| #98 | Plano determinístico, até oito consultas, dedup e prazo | contradições; comparação representativa |
| #99 | Evidências com hash e linhas, cobertura e lacunas | contradições e fatos/hipóteses (NOT_EVALUATED) |
| #100 | Orçamento em bytes, trechos inteiros, alternância por categoria | tokens reais, p95 |
| #101 | Operação HTTP com feature flag, testada com cliente HTTP | adaptador em consumidor real; reconsulta por identificador |
| #102 | ensaio curto com seis tarefas | tarefas reais com agente, margem de qualidade pré-registrada (NOT_TESTED) |

Decisão: **ADIAR** a adoção. Testes com fixtures não demonstram utilidade em tarefa real. O prazo só é verificado entre consultas. As issues e tarefas continuam abertas.

## Ensaio local com modelo real

Revisão `896eb17`, Ollama `qwen3-embedding:0.6b`, pgvector descartável, 96 trechos. Todos os controles do piloto passaram. [Evidência](../benchmark/evidencia-ke-m12-tarefas.json); [tarefas fixadas antes da execução](../benchmark/tarefas-m12-smoke.json).

| Variante | Arquivos esperados | Bytes por tarefa | Latência |
|---|---:|---:|---:|
| Consulta única (10 trechos) | 11/12 | 18,7–20,1 KB | 0,33–0,37 s |
| Pacote, 50 KB | 12/12 | 39,1–49,5 KB | 1,3–1,6 s |
| Pacote, 20 KB (exploratório) | 12/12 | 18,5–20,0 KB | não registrada |

A diferença é de um arquivo em uma tarefa e não demonstra superioridade. O pacote de 50 KB devolve cerca de um quarto a um terço do corpus. A latência passa do limite de 500 ms usado no M11. **ADIAR** a adoção.

A primeira execução (`f2fc420`) passou nos controles, mas a limpeza falhou no PowerShell 5.1 (`Process.Kill(bool)`). Os processos foram encerrados à mão e o script foi corrigido.
