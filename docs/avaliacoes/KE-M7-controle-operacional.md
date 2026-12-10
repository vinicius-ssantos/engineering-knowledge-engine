# KE-M7 — Controle operacional, evidências e segurança no Spring AI

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO.
Complementa [o inventário consolidado](KE-M7-spring-ai.md), [a recuperação estrutural](KE-M7-recuperacao-estrutural.md) e o [épico #26](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/26). Não substitui a change OpenSpec #27 nem autoriza adoção.

## Escopo e origem tecnológica

Avaliar o Spring AI 2.1 fixado pelo projeto, confirmando cada API, artefato, versão, licença, dependência e compatibilidade no upstream durante #27. Distinguir:
- Candidatos do núcleo Spring AI: UsageAccumulator/UsageCalculator, ToolContext, returnDirect, Session Recall e eventos, PromptTemplate/TemplateRenderer, Responses API, Modular RAG, MCP Resources/Prompts/Completions e leitores de documentos.
- Extensões comunitárias: Spring AI Decision Extensions (DecisionGuardrailAdvisor, DecisionSelfRefineAdvisor e DecisionJudge), Spring AI Session Extensions (estados de turno e armazenamento candidato).
- Infraestrutura complementar: mecanismos de retry do Spring AI, resiliência do Spring Framework e circuit breakers Spring Cloud; verificar versões e compatibilidade.
- Propostas próprias: registro de prompts, orçamento global, contrato de evidência e política segura de ingestão.

A atribuição anterior de DecisionGuardrailAdvisor ao núcleo deve ser corrigida: tratar como extensão comunitária candidata, não API garantida do núcleo. Nenhuma extensão é dependência obrigatória.

## Backlog e reaproveitamento

| Capacidade | Issue(s) | Disposição |
|---|---|---|
| UsageAccumulator/UsageCalculator | #33, #44 | Refinamento P0 |
| Return Direct | #57 | Refinamento P0 |
| ToolContext | #74 | Nova P0 |
| DecisionSelfRefineAdvisor | #75 | Nova P1 |
| Session Recall/eventos | #43 | Refinamento P1 |
| Session Extensions | #34, #43 | Refinamento P1 |
| Prompt Engineering Registry | #76 | Nova P0 |
| Resiliência e orçamento global | #77 | Nova P0 |
| OpenAI Responses API | #56, #58 | Refinamento P1 |
| Grounded Responses | #78 | Nova P0 |
| MCP Resources/Prompts/Completions | #50 | Refinamento P1 |
| Ingestão segura | #79 | Nova P0 |
| Origem Decision Guardrails | #73 | Correção de atribuição |

## 1. Contabilidade econômica e retorno direto

Avaliar UsageAccumulator e UsageCalculator para somar consumo observado de chamadas recursivas, ferramentas, validações, retries, refinamentos e cache, quando o provedor disponibiliza metadados. Correlacionar por tarefa, agente, modelo, sessão, projeto e etapa. Diferenciar previsto, observado, acumulado, cacheado e desconhecido; não converter ausência em zero, nem contagem API em consumo de cotas de assinatura. Validar deduplicação por ID de operação e contabilização de falhas, comparar contra fixtures de consumo conhecido. Exemplo hipotético: sete chamadas de 4.000, 2.000, 6.000, 8.000, 3.000, 4.000 e 1.000 tokens somam 28.000, embora a última reporte apenas 1.000. Não é medição do projeto.

Return Direct: confirmar semântica de returnDirect=true, inclusive múltiplas ferramentas e falhas. Comparar (A) LLM → ferramenta → LLM, (B) LLM → ferramenta → resultado direto e (C) chamada determinística sem LLM quando a intenção já é conhecida. Aplicar autorização, sanitização, contrato e egress também no retorno direto. Medir qualidade, latência e chamadas/tokens totais. Não usar retorno direto para contornar políticas.

## 2. ToolContext e fronteira de confiança (#74)

O modelo pode informar termos de consulta e parâmetros não autoritativos, não identidade, permissões, escopo ou revisão autorizada. ToolContext é candidato para transportar atributos fornecidos pela fronteira autenticada e correlação de tarefa, sem inseri-los no schema que o LLM preenche. Não é autenticação por si só; serviço proprietário revalida autorização e revogação, inclusive em concorrência e fallback. Revisar ContextoApiController e IntegracaoOptinService, preservando distinção entre hipótese estática e exploração comprovada. Fixtures: identidade ausente/forjada, escopo adulterado, revogação, corridas, argumentos conflitantes e logs; negar acesso e egress indevidos.

## 3. Autocorreção limitada (#75)

Comparar resposta única, correção baseada em teste determinístico e DecisionSelfRefineAdvisor/DecisionJudge comunitários. Fluxo: gerar → validar contrato e avaliar → corrigir somente se houver progresso e orçamento → validação independente. Limite candidato: até duas correções, deadline, orçamento cumulativo e cancelamento. Medir qualidade final, custo total, latência, falsos positivos/negativos e regressão; uma decisão do modelo não qualifica código ou merge. Não exigir debate entre agentes, chamadas pagas ou aprovação humana. Falha de avaliador deve seguir política, sem promover resultado inválido.

## 4. Memória de sessão e extensões (#34/#43)

Avaliar SessionService.searchEvents(), conversation_search e eventos personalizados sem carregar automaticamente todo o histórico. Recuperar erros, resultados de ferramentas, decisões e referências de evidências sob escopo autenticado, retenção e revogação. Separar histórico da sessão, memória técnica e journal autoritativo. Session Extensions: mapear estados reais do artefato comunitário; IDLE/RUNNING/INTERRUPTED/REQUIRES_ACTION/COMPLETED são exemplos conceituais, não enum garantido. Comparar persistência existente antes de Kafka. Não criar segundo dono de continuação nem substituir fencing, reconciliação ou auditoria. Ação pendente pode ser resolvida automaticamente sob política autorizada.

## 5. Registro versionado de prompts (#76)

Aproveitar PromptTemplate e TemplateRenderer como candidatos, com recursos versionados em Git. Estrutura proposta: prompts/architecture/, prompts/implementation/, prompts/quality/, prompts/security/ e manifesto. Cada registro possui ID, revisão/hash, finalidade, variáveis permitidas, capacidades do modelo, contrato de saída, orçamento e referência normativa. Não duplicar skills ou OpenSpec, nem permitir que conteúdo recuperado se transforme em instrução autoritativa. Testar renderização, variáveis inesperadas, escape, regressão, rollback e compatibilidade. Comparar prompt genérico e específico com mesmo modelo/corpus, métricas de qualidade, tokens e latência; holdout separado. Não alegar otimização sem medida.

## 6. Resiliência e orçamento global (#77)

Avaliar retries, timeout, backpressure, concorrência e circuit breaker com versões fixadas. Um único orçamento lógico por tarefa limita tentativas acumuladas em camadas (framework, Gateway, orquestrador e executor). Exemplo teórico: três tentativas totais por camada em quatro camadas aninhadas podem produzir 81 chamadas na última camada se todas falharem; não é configuração atual. Classificar falhas transitórias/permanentes e negativas de segurança; não repetir operação externa com resultado desconhecido sem reconciliação. Fallback lexical é candidato quando embeddings estão indisponíveis, desde que autorizado e sinalizado como degradado; nunca contornar negação de acesso ou chamar provedor pago implicitamente. Testar indisponibilidade, deadline, concorrência, recuperação de circuit, cancelamento, orçamento e telemetria.

## 7. Responses API e MCP (#56/#58/#50)

Comparar OpenAiResponsesChatModel e Chat Completions com fixtures offline, tipos de mensagem, streaming, metadados, categorias de término disponíveis, custo e compatibilidade. Mapear conclusão/truncamento/filtragem/tool call/desconhecido sem presumir nomes de constantes ou portabilidade de estados opacos. Hosted tools não podem contornar Gateway, sandbox, autorização ou egress. Não confundir API comercial com assinatura.

Avaliar @McpResource, @McpPrompt e @McpComplete conforme versão; prototipar contratos de recursos e instruções dentro da fronteira existente. Exemplos conceituais: knowledge://repositories, knowledge://repository/{id}/adr, /specification, /evidence/{sha}, /dependencies. Não são endpoints existentes. Validar identidade, escopo por URI, parâmetros, revogação, resolução e proteção de conteúdo; não expor superfície MCP pública adicional nem modificar outro repo.

## 8. Grounded Responses (#78)

Usar Modular RAG como base para contrato estruturado de resposta de engenharia. Exemplo de estado candidato:

```json
{
  "status": "INSUFFICIENT_EVIDENCE",
  "confidence": null,
  "findings": [],
  "evidence": [],
  "missingInformation": ["Implementacao na revisao solicitada"],
  "requiresAdditionalRetrieval": true
}
```

Cada afirmação factual deve referenciar evidência disponível por repo/SHA/caminho/linhas/hash, distinguindo hipótese, informação normativa e dado não confiável. Verificar existência e escopo deterministicamente; validar suporte semântico separadamente. Citação válida não garante que a afirmação seja sustentada. Sem evidência suficiente, sinalizar lacuna e limitar busca adicional pelo orçamento, não inventar confiança numérica. Testar ausência/contradição, SHA errado, citação inexistente, prompt injection e escopo; medir precisão/cobertura de referências, abstention, qualidade e custo.

## 9. Ingestão segura de documentos (#79)

Antes de ampliar Tika/PDF/multimodal, verificar advisories oficiais, versões afetadas e corrigidas, dependências transitivas e exposição real. Candidatos levantados para verificação: CVE-2026-59337 (logs/prompts), -59338 (Tika/memória), -59339 (recursão/filtros), -59340 (PDF), -59361 (filtros Redis), -59417 (cache). Identificadores e associação devem ser confirmados upstream; não afirmar vulnerabilidade do projeto pelo anúncio de correção. Manter inventário/SBOM e evidência de patch. Limitar tipo, tamanho, páginas, tempo, memória, profundidade, descompressão e caminhos; usar fixtures sintéticas seguras, processo isolado quando necessário, limpeza e publicação atômica. Preservar hash e origem; tratar metadados e conteúdo como não confiáveis. Testar falha parcial, tipo proibido, parser interrompido, revogação e limites; não enviar documentos privados para serviços externos sem autorização.

## 10. Sequência e aceitação

#74/#79 complementam #46/#67/#66/#61 antes da ampliação de exposição. #76 define instruções versionadas; #77 e #33/#44 estabelecem contabilidade e limites antes de #75/#57. #78 depende da recuperação corrigida #39, procedência #66/#70, contrato #45 e orçamento #72. #36 consolida as 52 issues técnicas (#27–#61 e #63–#79, incluindo #36); #62 é PR. Comparar baseline corrigida e ablações, medir qualidade equivalente, consumo total e falhas; fixar limites antes do ensaio. GO/NO-GO/ADIAR por capacidade, evidência vinculada ao SHA. Sem gates humanos obrigatórios, sem flexibilizar controles técnicos; não adotar todas as bibliotecas por obrigação.

## Referências de partida a validar na #27

- https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now/
- https://docs.spring.io/spring-ai/reference/api/advisors-recursive.html
- https://docs.spring.io/spring-ai/reference/api/session/recall.html
- https://docs.spring.io/spring-ai/reference/api/tools.html
- https://docs.spring.io/spring-ai/reference/
- https://spring-ai-community.github.io/spring-ai-decision-extensions/latest/
- https://spring-ai-community.github.io/spring-ai-session-extensions/latest/
- https://spring.io/security

Nenhum teste, benchmark, alteração de código funcional, chamada paga ou adoção produtiva foi realizado por esta documentação. As APIs e os advisories são candidatos da pesquisa anterior, a confirmar na versão fixada.
