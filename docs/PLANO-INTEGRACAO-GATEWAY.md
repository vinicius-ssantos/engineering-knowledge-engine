# Plano: integrar o KE ao Gateway (#95)

Estado: fases 1 a 3 executadas, decisão **ADIAR**; fase 4 não executada. Base: `central-mcp-gateway` `6aea20f` (v0.55.0) e `personal-platform-infra` na `main`, lidos sem alteração.

## O que já existe e o que falta

| Ponto | Situação |
|---|---|
| Protocolo | O Gateway fala MCP sobre HTTP; o KE expõe só REST. Falta um adaptador MCP no KE. |
| Registro | O Gateway aceita upstream em tempo de execução (`POST` na rota `upstreams` da API de administração), com `GATEWAY_DYNAMIC_UPSTREAMS_ENABLED`. Não exige mudar código. Sem Redis, o registro some ao reiniciar. |
| Classificação da tool | `prepare_task_context` seria tratada como **escrita**. `get_task_context` é classificada como leitura (verificado com `guess_risk`). |
| Escopo OAuth | A tool de leitura exige `<id do upstream>:read`; com id `ke`, `ke:read`. |
| Credencial | Cabeçalho fixo no registro; `${VAR}` só expande variáveis `GATEWAY_UPSTREAM_HDR_*`. |
| Identidade | O Gateway envia `X-Request-ID`, mas **não** envia quem é o chamador. O KE só atesta a credencial de serviço. |
| Snapshot | A concessão fixa repositório, commit e geração. Cada commit novo exige reingestão e nova concessão. |

## Fases

1. **Adaptador MCP (só neste repositório).** `POST /mcp` com `initialize`, `tools/list` e `tools/call`, desligado por padrão (`ke.v1.mcp.enabled`) e em loopback. Uma tool, `get_task_context`, com `tarefaRef`, `tipo`, `objetivo` e `maxBytes`. Repositório, commit e geração vêm da concessão, não do agente. Declarar `content_trust_risk: untrusted`. Reusar a autorização e o compilador atuais, sem caminho paralelo.
2. **Gateway isolado no computador.** Uma segunda instância do Gateway, só em loopback, em porta própria, sem Redis, registrando apenas o KE. Não toca os contêineres em uso.
3. **Consumidor real.** Um agente (Claude Code) conectado a essa instância resolve tarefas pré-registradas com e sem a tool. Medir acerto, chamadas, bytes e tempo; testar flag desligada, negação, revogação, timeout e rollback. É o que decide GO/NO-GO/ADIAR.
4. **Gateway compartilhado (só com pedido específico).** Registrar `ke`, conceder `ke:read` e empacotar o KE (não há Dockerfile; hoje ele escuta só em `127.0.0.1`). Exige mudar o `personal-platform-infra` e reiniciar o Gateway.

As fases 1 a 3 não alteram os outros dois repositórios.

## Decisão de identidade: opção A

A #95 pede identidade atestada pelo Gateway. Duas opções:

- **A (adotada para o piloto):** o KE confia na credencial de serviço do Gateway; o Gateway autentica o agente e a auditoria é correlacionada por `X-Request-ID`. Simples, mas não prova no KE quem é o usuário final. Registrar como limitação, sem marcar o critério como PASS integral.
- **B:** o Gateway passa a enviar uma asserção assinada do chamador e o KE a valida. Atende o critério, mas muda o código do Gateway.

## Fase 1: evidência

`mvn -B clean verify` com pgvector descartável: 90 testes, 0 falhas, 5 ignorados. Cobre MCP sobre HTTP real com busca lexical e revogação. A função de descoberta do Gateway `6aea20f` classifica a tool como `read-only`, `untrusted`, `auto_allowed_read`. Ainda **NOT_TESTED**: uma instância do Gateway chamando o KE e a busca híbrida por esta rota.

## Fase 2: evidência

Gateway `6aea20f` isolado, KE `fbab25f`, modelo real, `scripts/ke-m11-pilot.ps1 -GatewayDir`. [Evidência](../benchmark/evidencia-ke-m11-gateway-isolado.json).

- **Com a proteção de conteúdo ligada (padrão), o Gateway bloqueia a tool** (`DYNAMIC_TOOL_BLOCKED`): no caminho dinâmico não há confirmação para conteúdo `untrusted`.
- As checagens abaixo rodaram com `GATEWAY_CONTENT_TRUST_ENFORCEMENT=false`, só na instância descartável. Seis tarefas com 12/12 arquivos esperados, credencial errada recusada, revogação sem conteúdo e remoção do upstream impede a chamada.
- Latência de 30 chamadas: p50 371 ms, p95 445 ms. Uma chamada levou 2696 ms, logo depois de uma espera pelo limite; a causa provável é a recarga do modelo, não verificada.
- O limite padrão (30 por minuto no grupo `gateway`) gerou 6 esperas. A espera não entra nas latências.

**Para a fase 4:** o caminho dinâmico não serve sem desligar a proteção. A alternativa é uma entrada estática `ke.get_task_context` no catálogo do Gateway, marcada como `untrusted`, que usa confirmação por token em duas etapas. Exige mudar o `central-mcp-gateway`. Não declarar o conteúdo como confiável.

## Fase 3: resultado

Claude Code (`claude-sonnet-4-6`), seis perguntas e critério [fixados antes](../benchmark/tarefas-fase3.json), duas repetições, com e sem a tool, 406 trechos. [Evidência](../benchmark/evidencia-ke-m11-fase3-agente.json).

| Mediana por execução | Sem a tool | Com a tool |
|---|---:|---:|
| Acerto | 100% | 100% |
| Tokens de entrada, com cache | 37,9 mil | 68,0 mil |
| Chamadas de ferramenta | 3,5 | 3 |
| Duração | 16,4 s | 25,9 s |
| Custo estimado, 12 execuções | US$ 0,59 | US$ 1,05 |

**ADIAR**, pelo critério registrado: o acerto não caiu, mas não houve redução de 20% em tokens ou chamadas, e a duração piorou. Nesta amostra a tool só acrescentou custo.

Limites: as perguntas saturaram (100% nas duas condições), então não medem ganho de qualidade; são de consulta, num repositório pequeno em que `Grep` basta; o prompt mandava usar a tool primeiro; o caminho pelo Gateway usa a tool genérica de invocação, que pode custar mais que uma tool direta. O corpus não inclui `.ps1`, assunto de uma das perguntas.

**Recomendação:** não executar a fase 4 com esta evidência. Reavaliar só com tarefas em que a busca textual falhe (repositório maior ou vários repositórios).

## Rollback

Fases 1 a 3: desligar a flag e encerrar a instância isolada. Fase 4: remover o registro `ke`, retirar `ke:read` e revogar a concessão.
