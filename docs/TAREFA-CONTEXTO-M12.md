# M12: contexto por tarefa e escopo do v1

## Escopo de finalização

O operador pediu a finalização do projeto. O v1 fica delimitado ao M11 local e ao M12. Gateway e consumidor externo, M13 a M18 e as pesquisas ficam **ADIAR**: nada deles está implementado ou aprovado.

## Estado sobre `4b6b672d72aaeb6e95300ff6e72edc0e2554276f`

JDK 21, `mvn -B clean verify` com PostgreSQL/pgvector descartável: 83 testes, 0 falhas, 5 ignorados. `openspec validate --all --strict`: 22 de 22.

| Issue | Feito | Falta |
|---|---|---|
| #97 | Contrato v1 com cinco tipos, escopo e orçamento validados | exemplos por tipo, teste de compatibilidade entre versões |
| #98 | Plano determinístico, até oito consultas, dedup e prazo | comparação com consulta única; contradições |
| #99 | Evidências com hash e linhas, cobertura e lacunas | contradições e fatos/hipóteses (NOT_EVALUATED) |
| #100 | Orçamento em bytes, trechos inteiros, alternância por categoria | tokens reais, p95 |
| #101 | Operação HTTP com feature flag, testada com cliente HTTP | adaptador em consumidor real; reconsulta por identificador |
| #102 | nada | tarefas reais comparadas (NOT_TESTED) |

Decisão: **ADIAR** a adoção. Testes com fixtures não demonstram utilidade em tarefa real. O prazo só é verificado entre consultas. As issues e tarefas continuam abertas.
