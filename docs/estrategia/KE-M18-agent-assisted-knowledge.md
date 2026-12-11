# KE-M18 — Agent-Assisted Knowledge Intelligence

Data: 2026-12-10. Estado: PROPOSTA / NÃO IMPLEMENTADO / NÃO QUALIFICADO. [Milestone nativa KE-M18](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/19). Base observada: bffbc46c0bc31b7805c3bf73f58006cc994c42a1. Extensão opcional ao programa KE-M11–KE-M17; não muda seu caminho crítico nem comprova maturidade 9,5.

## 1. Propósito

O Knowledge Engine deve identificar aquilo que não sabe, selecionar o método de aquisição de conhecimento mais simples suficiente, solicitar análises especializadas quando justificadas e incorporar somente conhecimento verificável. Codex e Claude também são consumidores do contexto KE. Não criar um segundo executor, scheduler, gateway de autorização, gestor de credenciais ou autoridade financeira.

Três modalidades:
1. Agentes externos consultam KE via API/MCP autorizado e Context Compiler (#35/#50/#101). Prioridade fundamental, independente de M18.
2. KE utiliza inferência especializada por Spring AI ChatModel/EmbeddingModel, local primeiro e remota somente quando admitida (#33/#56).
3. KE delega investigação delimitada a Agent Runtime, que seleciona adaptador de agente, controla execução e retorna evidências. Esta é a extensão M18. Não delegar implementação completa, edição Git ou decisões de merge como parte de aquisição de conhecimento.

## 2. Fronteiras e arquitetura candidata

```mermaid
flowchart TD
  C[Agentes consumidores] --> G[Gateway e autorizacao]
  G --> K[Knowledge Engine e Context Compiler]
  K --> D[SQL Git AST RAG grafo memoria]
  K --> S[Porta de inferencia Spring AI]
  S --> L[Modelos admitidos locais ou remotos]
  K --> P[AgentAnalysisPort]
  P --> A[Politica economica AES e autorizacao]
  A --> R[Agent Runtime existente]
  R --> X[Codex SDK ou App Server]
  R --> Y[Claude Agent SDK]
  X --> V[Resultado candidato]
  Y --> V
  V --> K
  K --> E[Validacao e promocao de evidencia]
```

| Componente | Responsabilidade |
|---|---|
| KE | detectar lacunas; preparar pedido mínimo; validar e recuperar conhecimento |
| Gateway | identidade, escopo, revogação e egress |
| AES / política econômica existente | admissão, FinancialGrant quando aplicável, limites, escolha de executor entre opções autorizadas |
| Runtime / Workspace | fila, sandbox, sessão, ferramentas, cancelamento, journal, recursos e efeitos de execução |
| Git Authority | autoridade de integração e publicação; KE não a substitui |
| Adaptadores | traduzir contrato para SDK/protocolo oficial, mapear capacidades e erros |

A arquitetura é hipótese de integração, não afirma que os componentes externos já implementam as portas. Validar contratos reais e autorização antes de alterações em outros repositórios. Java/Spring AI continua no núcleo; TypeScript/Python/CLI somente no adaptador externo se necessário. Preferir extensão do runtime existente a serviço novo.

## 3. Alternativas oficiais a qualificar (#131)

| Opção | Uso candidato | Condição |
|---|---|---|
| Spring AI ChatModel / EmbeddingModel | inferência direta e estruturada, sem harness obrigatório | comparar custo e qualidade; verificar API e capacidades por versão |
| Codex SDK (TypeScript/Python) | jobs de análise em thread local controlada | fixar pacote/runtime, modelo, sandbox, sessão e medição |
| Codex App Server | eventos, sessões e integração profunda de clientes | alternativa ao SDK, não duplicar ambos; stdio local preferido; não expor WebSocket experimental |
| Claude Agent SDK (Python/TypeScript) | investigação com harness Claude Code, ferramentas, hooks e sessão | limitar capacidades e configuração; autenticação admitida |
| ACP Harness Client | adaptador padronizado candidato | somente se paridade e benefício demonstrados em #49 |

Documentação oficial consultada em 10/12/2026: Codex SDK oferece controle programático e retomada de threads; App Server tem protocolo próprio e eventos; Claude Agent SDK oferece loop de agente e ferramentas. Não confundir SDKs de clientes de API, harnesses de agentes e MCP. O comando Codex MCP server legado é indicado como removido na documentação atual; avaliar integração por MCP como consumidor e App Server para controle do agente, não depender de comando obsoleto. Versões exatas, licenças, autenticação, compatibilidade e custos ainda precisam ser fixados/testados. Nenhuma instalação realizada.

## 4. Contrato candidato AgentAnalysisPort (#130)

Pedido conceitual (nomes ilustrativos, não API existente):
```json
{
  "schemaVersion": 1,
  "requestId": "analysis-001",
  "taskRef": "task-001",
  "purpose": "CONTRACT_IMPACT",
  "sources": [{"repository": "example/service", "commitSha": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "generation": "qualified-generation"}],
  "question": "Quais consumidores podem ser afetados por esta alteracao?",
  "evidenceRefs": [],
  "limits": {"maxToolCalls": 12, "maxTurns": 3, "timeoutMs": 60000},
  "requiredCapabilities": ["READ_ONLY", "STRUCTURED_OUTPUT"],
  "budgetRef": "external-admission-reference"
}
```
Identidade, escopo, grant, custo e permissões provêm de contexto confiável e autoridade externa, nunca de campos autopreenchidos. Números são exemplos não limites aprovados. O runtime deve admitir ou negar antes de despachar.

Resultado: schemaVersion, requestId, runtimeJobRef, status (COMPLETED, INSUFFICIENT_EVIDENCE, DENIED, BUDGET_EXHAUSTED, UNAVAILABLE, CANCELLED, FAILED), claims candidatos com tipo fato/hipótese, referências repo/SHA/geração/path/linhas/hash, lacunas, versão de adapter/modelo, uso observado e desconhecido, eventos de execução sanitizados. Resultado não é autorização nem fato automaticamente. Ausência de métricas não equivale a zero. Sem chain-of-thought privado.

## 5. Adaptive Knowledge Intelligence (#132)

Escalonamento candidato, não sequência obrigatória:
- L0: regras determinísticas, SQL, Git, AST, cache validado.
- L1: RAG, embeddings, ranking, grafo.
- L2: modelos locais especializados para extração/classificação.
- L3: inferência remota admitida via porta existente.
- L4: investigação delimitada pelo runtime e SDK autorizado.
- L5: revisão independente seletiva, quando risco/contradição justificar custo.

KE detecta insuficiência por cobertura, referências faltantes, contradições, atualidade ou confiança calibrada; não confia exclusivamente em autoconfiança do modelo. Política externa admite opções; escolher a mais simples suficiente. Orçamento, prazo, chamadas e profundidade globais; dedup/idempotência de pedido, limite de recursão, prevenção de loop KE→agente→KE, backpressure, cancelamento, reconciliação de efeitos e retries limitados. Se autorização ou informação econômica insuficiente: retornar estado explícito, não escalar implicitamente. Sem fallback pago automático.

Autenticação: distinguir API, planos de assinatura e mecanismos oficiais de identidade de workload. Não tratar assinatura como acesso gratuito ou ilimitado. A documentação Anthropic limita uso de login/cotas claude.ai por terceiros sem aprovação prévia; utilizar métodos admitidos de API, quando aplicável. Para Codex verificar modalidade oficial suportada por interface e workspace. Não extrair, compartilhar ou reutilizar tokens de sessão fora do contrato autorizado. Nenhuma chamada real nesta proposta.

## 6. Capacidades de investigação e validação (#133)

Deep Repository Analysis (lacunas, símbolos, regras de negócio), Knowledge Enrichment (contratos e relações), Knowledge Validation (contradições), Deep Impact Analysis (mudança e consumidores), Knowledge Consolidation (experiências verificadas), Independent Knowledge Review (segundo agente quando necessário). Cada capacidade entrega hipóteses e fontes, nunca alterações em código ou regras por padrão.

Read-only por sandbox efetiva e allowlist de ferramentas, não só prompt. Workspace de snapshot autorizado, sem credenciais herdadas desnecessárias, shell arbitrário, rede/egress ou escrita por padrão. Controlar configuração automática, skills, plugins, MCP e hooks vindos de conteúdo não confiável; bloquear prompt injection e exfiltração. Não desabilitar segurança do SDK para obter autonomia. Se ferramenta exige aprovação não disponível e não há política automática autorizada, negar operação e avaliar alternativa. Não introduzir gate humano obrigatório no projeto.

Validação: reabrir evidência autorizada no SHA, verificar hash e linhas, suportar semanticamente cada claim, rotular inferências, contradições e lacunas. Revisão de segundo agente não substitui verificação determinística. Promoção de conhecimento somente após regras de qualificação; nunca transformar texto recuperado em política. Cache por escopo/identidade aplicável, fonte, geração, versão de modelo/adapter/prompt/política; revalidar revogação e frescor na recuperação, invalidar com sync, não vazar entre tenants. Rollback desabilita delegação e mantém recuperação convencional.

## 7. Qualificação (#134)

Pré-registrar A: KE convencional, B: inferência direta, C: agente especializado; revisão seletiva como ablação adicional. Mesmo corpus/tarefas/escopo e critérios de sucesso; separar dev/holdout, não contaminar memória. Medir cobertura de evidências e precisão semântica, referências válidas, abstenção, qualidade downstream, p50/p95, chamadas, tokens observados/desconhecidos, custo acumulado de todas as tentativas e custo por tarefa validada, recursos, reutilização e invalidação. Custo por sucesso indefinido se não houver sucesso. Avaliar cold/warm cache e custo amortizado explicitamente. Zero violações nas fixtures mandatórias. Comparar com solução mais simples; GO apenas por ganho incremental e segurança. NO-GO/ADIAR aceitáveis; doubles offline qualificam contrato, não produtividade real. Não exigir Codex e Claude simultaneamente: uma alternativa qualificada pode bastar.

## 8. Ordem e rastreabilidade

| Issue | Entrega | Ordem |
|---|---|---|
| #130 | contrato e fronteiras | primeiro |
| #131 | adaptadores candidatos no runtime | após #130, paralelo a #132 |
| #132 | escalonamento/admissão | após #130 |
| #133 | enriquecimento/validação/cache/revisão | após #131/#132 |
| #134 | benchmark e disposição final | após #133 |

Change `deliver-agent-assisted-knowledge`. Predecessor de fechamento: deliver-context-compiler (KE-M12); fundação M11 herdada. Estudos/fixtures de contrato podem começar antes sem bloquear M11. Para casos de grafo, impacto e memória, exigir artefatos qualificados de M14/M15/M16 correspondentes, ou limitar escopo e registrar ADIAR; não inventar dependência global. M18 não é predecessor de M17 nem requisito para a nota 9,5 do programa atual. Se houver ganho e necessidade comprovados, futura revisão da rubrica por IA antes de holdout, com ADR.

## 9. Referências oficiais

- https://developers.openai.com/codex/sdk
- https://developers.openai.com/codex/app-server
- https://developers.openai.com/blog/codex-as-a-platform
- https://developers.openai.com/pt-BR/docs/enterprise/workload-identity
- https://code.claude.com/docs/en/agent-sdk/overview
- https://docs.spring.io/spring-ai/reference/api/chatmodel.html

Governança: OpenSpec e ADR PT-BR; decisões, edição, testes e revisão automatizada por IA autorizada. Gates técnicos, autorização e orçamento preservados. Sem instalação, execução de agente, consumo pago, alteração de outros repositórios ou qualificação nesta documentação.


## 10. Refinamento de fronteira (11/12/2026)
O repositorio privado agent-orchestrator (AO) passa a ser candidato explicito ao papel de coordenacao e adaptadores SDK. O MCP Code Runtime continua dono da composicao de ferramentas; AO integra Workspace/Gateway/AES/Git Authority, sem duplicar suas autoridades. Contrato SAI-17 e issues #130-134 permanecem no KE para consumo e verificacao de evidencias, nao implementacao de SDK dentro do KE. AO-28/29/30 no AO coordenam consumo e investigacao read-only; sem dependencia circular. Primeiro consumidor KE-M11 permanece independente. Nenhuma integracao AO comprovada por esta alteracao.
