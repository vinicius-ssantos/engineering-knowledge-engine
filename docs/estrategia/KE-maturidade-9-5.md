# Estratégia de produto e maturidade 9,5/10 — Engineering Knowledge Engine

Data: 2026-12-10. Estado: PLANEJADO / NÃO QUALIFICADO. Revisão da main avaliada: c8dadd878063148f3b610c43f57f42223776520c. Programa [#127](https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/127). Preserva as 63 avaliações de KE-M7–KE-M10 e o épico #26. O programa não é autorização de implantação produtiva nem promessa de nota.

## 1. Propósito primordial

Transformar uma tarefa de engenharia em conhecimento técnico confiável, atualizado, suficiente, econômico e pronto para utilização por qualquer agente autorizado. O valor primário é reduzir a descoberta e interpretação repetidas de código, requisitos, testes, contratos, decisões e experiências.

O KE é responsável por ingestão autorizada, recuperação, relações, evidências, montagem de contexto, frescor, memória técnica e diagnóstico. Gateway mantém identidade/autorização; AES e executores mantêm planejamento operacional, orçamento, execução e journal; Git Authority/Git mantêm autoridade de revisão, merge e publicação. KE fornece recomendações e evidências, não autorização nem decisão de merge. Não criar outro executor ou gateway. Integração opt-in, sem nova superfície pública por padrão.

## 2. Diagnóstico e critérios de maturidade

Avaliação qualitativa inicial: propósito 9, utilidade 6, eficiência 5,5, eficácia 6, operação 4, integração 4; nota geral aproximada 6 e potencial estratégico 9,5. Não são métricas executadas. Main contém ingestão, embeddings locais, pgvector, recuperação lexical/vetorial/RRF, API REST, filtro básico, integração interna opt-in e gate que lê JSON. Não foi comprovada operação contínua com consumidor real. O histórico M5 registra 92% vetorial, 74% híbrido e 58% lexical, não desempenho do Java atual; M6 estima 90% code-aware por análise estática. #80 trata reconciliação. Riscos observados: retorno do primeiro chunk do caminho, score zerado, revisão não filtrada explicitamente, necessidade de validar SQL/ranking, identidade/escopo e conteúdo de snapshot. Não declarar exploração ou falha de produção sem reprodução.

Nota 9,5 é alvo qualitativo condicionado ao gate #126, não porcentagem de tarefas fechadas. Proposta de rubrica para pré-registro em #91/#125: propósito e contratos (10%), utilidade downstream (25%), eficiência por tarefa validada (15%), eficácia/evidências (20%), maturidade operacional (15%), integração e adoção (15%). Para cada dimensão: 0 = inexistente; 4 = protótipo e fixtures parciais; 6 = operação demonstrada em piloto limitado; 8 = critérios atendidos em casos representativos com evidência reproduzível; 9 = integração/qualidade consistente e recuperação de falhas comprovada; 10 = desempenho e confiabilidade demonstrados no escopo definido, sem lacuna material. Interpolação justificada por evidência; não atribuir nota a dimensão NOT_TESTED. Alvo ≥9,5 ponderado e nenhuma dimensão <9 são candidatos a confirmar antes do ensaio, jamais substituem gates não compensáveis de autorização, procedência, qualidade e operação. A nota pode permanecer menor mesmo com milestones concluídas.

## 3. Arquitetura de produto candidata

```mermaid
flowchart TD
  A[Agente consumidor autorizado] --> B[Gateway e fronteira de identidade]
  B --> C[Task Context Contract]
  C --> D[Planejador deterministico de recuperacao]
  D --> E[Recuperacao lexical e vetorial]
  D --> F[Grafo e contratos]
  D --> G[Memoria de experiencias]
  E --> H[Resolver evidencias por SHA]
  F --> H
  G --> H
  H --> I[Montar contexto com orcamento e lacunas]
  I --> J[Pacote qualificado para consumidor]
  K[Fontes Git autorizadas] --> L[Sync incremental e geracoes]
  L --> E
  L --> F
  M[Resultados verificados de tarefas] --> G
  F --> N[Analise de impacto e testes]
  N --> I
```

Autorização vigente e revogação verificadas em cada acesso, traversal e resolução. Contexto normativo advém de política autoritativa, não texto ou modelo. Pacote inclui requisitos, restrições, código, contratos, testes, decisões, experiências não normativas, lacunas e referências. Não ocultar insuficiência; devolver estado explícito, por exemplo INSUFFICIENT_EVIDENCE ou STALE conforme contrato. Sem autonomia de execução própria. O Context Compiler pode funcionar com fontes simples e snapshot fixo, sem GraphRAG ou memória inicialmente.

## 4. Milestones de entrega e mapa de issues

As 36 issues técnicas #91–#126 e o épico #127 são entregas distintas das 63 pesquisas anteriores. Os links são objetos nativos GitHub. Os critérios de aceitação detalhados estão nas issues.

| Milestone | Issues | Resultado exigido |
|---|---|---|
| [KE-M11](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/12) | #91–#96 (6) | Serviço seguro e correto, piloto com consumidor real, baseline Java reproduzida |
| [KE-M12](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/13) | #97–#102 (6) | Context Compiler funcional e qualificado em tarefas |
| [KE-M13](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/14) | #103–#107 (5) | Sync contínuo, gerações atômicas, frescor e histórico |
| [KE-M14](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/15) | #108–#112 (5) | Grafo estrutural e relações verificáveis de contratos, requisitos e testes |
| [KE-M15](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/16) | #113–#116 (4) | Impacto de mudanças e inteligência de testes em consumidor real |
| [KE-M16](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/17) | #117–#121 (5) | Experiências verificadas compartilhadas entre consumidores |
| [KE-M17](https://github.com/vinicius-ssantos/engineering-knowledge-engine/milestone/18) | #122–#126 (5), épico #127 | Adoção, otimização, operação, benchmark independente e decisão de maturidade |

### KE-M11 — Fundação operacional (P0)

- #91 KE-M11-01: contrato de produto/OpenSpec/SLIs e critérios.
- #92 KE-M11-02: recuperação correta por trecho, revisão, ranking.
- #93 KE-M11-03: autorização autenticada, snapshot e egress.
- #94 KE-M11-04: execução local reprodutível, diagnóstico, restore/runbook.
- #95 KE-M11-05: primeiro consumidor real via fronteira existente.
- #96 KE-M11-06: requalificação Java e piloto.

Aceite: teste real PostgreSQL/Ollama em escopo autorizado, SHA exato, zero vazamento nas fixtures, revisão/trecho corretos, piloto consumindo contexto e medição sem KE. Não depende de adoção de Agent ou conclusão integral de #36. Reutilizar #39/#46/#61/#66/#67/#74/#80/#87.

### KE-M12 — Engineering Context Compiler (P0)

- #97 KE-M12-01: Task Context Contract e taxonomia.
- #98 KE-M12-02: plano de recuperação determinístico e limitado.
- #99 KE-M12-03: montagem do pacote com evidências e lacunas.
- #100 KE-M12-04: orçamento de tokens/bytes e compressão segura.
- #101 KE-M12-05: operação candidata prepare_task_context e consumidor.
- #102 KE-M12-06: comparação sem KE, busca corrigida e contexto compilado.

Aceite: bundle versionado, autorizado e reproduzível com fonte original; qualidade downstream não inferior conforme margem pré-registrada, redução de descoberta/contexto mensurada, integração real e rollback. Reutilizar #31/#45/#53/#64/#65/#70/#72/#78/#87. Sem exigir grafo ou memória para a primeira entrega.

### KE-M13 — Continuous Knowledge Sync (P1)

- #103 KE-M13-01: registro de fontes, opt-in, escopo e política.
- #104 KE-M13-02: diff Git, embeddings reutilizáveis e geração.
- #105 KE-M13-03: fila durável, reconciliação e publicação atômica.
- #106 KE-M13-04: frescor, histórico por SHA, revogação e invalidação.
- #107 KE-M13-05: piloto de atualização contínua.

Aceite: full scan equivalente ao incremental; nenhum índice parcial visível; revogação vigente prevalece sobre cache e história; eventos duplicados/fora de ordem e crash tratados; medir atraso p95 e custo em dois repos autorizados ou marcar bloqueio. Meta candidata de atualização p95 ≤5 min para mudanças pequenas em piloto (definir carga e orçamento). Reutilizar #41/#66/#82/#83/#86. Broker/Batch/JGit não obrigatórios.

### KE-M14 — Knowledge Graph (P1)

- #108 KE-M14-01: modelo de grafo, identidade e proveniência.
- #109 KE-M14-02: extração de símbolos e dependências.
- #110 KE-M14-03: inteligência de contratos e consumidores.
- #111 KE-M14-04: requisitos, ADRs, OpenSpec, testes e implementações.
- #112 KE-M14-05: GraphRAG e integração ao Compiler.

Aceite: precisão e cobertura de arestas medidas, desconhecidos explícitos, relações por revisão, escopo por nó/aresta, multi-hop limitado, ablação no bundle. Reutilizar #40/#63/#85/#88/#90; PostgreSQL primeiro, AST/SCIP/LST selecionados por evidência.

### KE-M15 — Impact Analysis e Test Intelligence (P1)

- #113 KE-M15-01: Semantic Change Set base/head.
- #114 KE-M15-02: impacto multirrepositório e compatibilidade.
- #115 KE-M15-03: testes afetados, cobertura e seleção conservadora.
- #116 KE-M15-04: relatório de impacto e risco para consumidor.

Aceite: evidências por SHA e tipo de impacto direto/transitivo/potencial/desconhecido, casos de quebra de contratos e consumidores não indexados, seleção sem omitir falhas conhecidas nas fixtures, fallback para suíte completa quando necessário. Não substituir gates obrigatórios. Reutilizar #63/#78/#85/#87.

### KE-M16 — Experience Memory (P1)

- #117 KE-M16-01: contrato interoperável de experiência.
- #118 KE-M16-02: captura de resultado e evidência pós-tarefa.
- #119 KE-M16-03: consolidação, contradição, expiração e retenção.
- #120 KE-M16-04: recuperação no Compiler.
- #121 KE-M16-05: memória compartilhada entre consumidores.

Aceite: experiência registrada por um consumidor e reutilizada por outro autorizado, procedência de testes, isolamento e revogação, holdout não contaminado, ganho de valor medido. Sem fine-tuning implícito ou coleta de raciocínio privado. Reutilizar #32/#43/#47/#58/#78/#87.

### KE-M17 — Adoção e qualificação estratégica

- #122 KE-M17-01: rollout opt-in e matriz de consumidores.
- #123 KE-M17-02: otimizações selecionadas por evidências.
- #124 KE-M17-03: carga, resiliência, recuperação e operação.
- #125 KE-M17-04: benchmark independente de produtividade.
- #126 KE-M17-05: release qualificada e gate de maturidade.
- #127: épico do programa.

Aceite: operação em escopo real, meta piloto de dois consumidores e três repos autorizados, evidência de produtividade, qualidade, recursos, segurança e disponibilidade no SHA. Se não houver autorização/recursos, BLOCKED/NOT_TESTED explícito; não fabricar aprovação. Otimizações individuais podem receber NO-GO/ADIAR se a alternativa simples satisfizer o requisito. Nenhum framework obrigatório.

## 5. Dependências e ordem executável

Caminho crítico inicial: #91 → #92 e #93 (paralelas) → #94 → #95 → #96 → #97 → #98 → #99 → #100 → #101 → #102. As avaliações existentes ligadas a cada entrega são fontes de evidência e experimentos específicos, não gates de conclusão integral de KE-M7. #36 fecha o inventário de pesquisa, não bloqueia MVP se subconjunto pertinente estiver qualificado. #80 baseline e #87 protocolo começam cedo; #96 usa piloto e protocolo, #125 usa produto evoluído. Não criar ciclo entre qualificação final de pesquisa e adoção.

#103 pode avançar após #93; #104–#107 seguem cadeia de sync. #108 utiliza #93/#106, #109–#111 dependem do grafo e #112 utiliza #99. #113–#116 seguem após relações pertinentes. #117 pode iniciar após #93/#97; #118–#121 usam invalidação #106 e Compiler #99/#101. #122/#123 podem iniciar quando os respectivos pilotos e ablações estiverem prontos; #124/#125/#126 consolidam todos os resultados. Implementar vertical slices com flag/rollback e evidência, não big bang. Códigos KE-Mxx-yy nas issues são estáveis e resolvidos pelo mapa acima.

## 6. Metas candidatas e protocolo de prova

Antes do ensaio, fixar tarefas, corpus autorizado, SHA/modelo, limiares e margens, orçamento, splits dev/holdout e regras de avaliação independente (#80/#87/#125). Comparar A sem KE, B KE corrigido, C KE evoluído; mesmo agente, ferramentas, orçamento e tarefas. Piloto ≥12 tarefas estratificadas, ampliar amostra se variabilidade impedir inferência. Medir intervalos/variabilidade, falhas e custos totais, não escolher limiar após observar holdout.

| Métrica | Alvo candidato |
|---|---|
| Recall@10 por trecho | ≥90%, com relevância rotulada independente |
| Revisão Git e procedência | 100% nas fixtures qualificadas |
| Citações/referências válidas | 100% nas fixtures; suporte semântico separado |
| Tokens totais por tarefa | ≥30% redução contra A, incluir falhas/otimização/compressão |
| Chamadas de descoberta | ≥40% redução contra A, contar todos os caminhos |
| Tempo de tarefa | ≥20% redução contra A, mesma carga/ambiente |
| Conclusão validada | Superior a A, com incerteza reportada |
| Segurança/isolamento | Zero violações nas fixtures mandatórias |
| Frescor, carga e restore | SLOs pré-registrados e testados (#107/#124) |
| Adoção | Consumidores reais, autorização e telemetria verificadas |

Custo por sucesso = custo total de todas tentativas / tarefas concluídas validadas; denominador zero = indefinido. Distinguir tokens/custo API/cota de assinatura. Não exigir ganho em todos os componentes isoladamente; o gate global deve demonstrar valor incremental real e não mascarar falhas críticas. GO/NO-GO/ADIAR por entrega e tecnologia, matriz PASS/FAIL/BLOCKED/NOT_TESTED com evidências SHA. Limiares são propostas e podem ser revisados antes do holdout com justificativa, não garantia de desempenho. Sem chamadas pagas não autorizadas.

## 7. Governança e integração

- Documentação PT-BR, OpenSpec e ADRs, commits/PRs rastreáveis, testes reproduzíveis, conferência do diff pelo próprio agente e decisão determinística. Sem gates humanos obrigatórios.
- Nenhuma ampliação de acesso, alteração de serviços compartilhados ou de outros repos sem autorização. Dados sensíveis não indexados ou enviados indevidamente.
- AES: consumo de contexto e experiência; Gateway/Repo Research: fronteira e adaptador; Runtime/Workspace: execução e arquivos relevantes; Git Authority: consumidor de evidências de impacto, não autoridade substituída; CertForge/VagaDeck/JobHunterAgent: potenciais pilotos autorizados. Não declarar integrações existentes sem prova.
- Manter 63 pesquisas anteriores; avaliar alternativas simples antes de bibliotecas novas. Não exigir implementação de toda pesquisa para atingir objetivo de produto. No momento todas as novas entregas estão abertas/não implementadas.
- Estratégia publicada na branch documental da PR #62; o CI do SHA anterior não qualifica a nova revisão. A criação das milestones/associação de issues é trabalho de planejamento, não funcionalidade implementada.
