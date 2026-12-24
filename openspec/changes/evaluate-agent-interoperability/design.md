# Design — Pesquisa: agentes, sessões e interoperabilidade

## Contexto
Laboratório isolado e contratos; comparar Java simples, Agent e candidatos externos; checkpoints, propagação, autorização, limites e replay, sem segundo executor.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #28 — Laboratório de compatibilidade Spring AI Agent
Verificar coordenadas e disponibilidade reais da versão experimental 0.8.0; Java 21, Boot 4.2, Spring AI 2.1, Maven, Ollama e testes offline. Isolar via módulo/perfil experimental, sem dependência no caminho padrão.

Critérios: Árvore de dependências e versões fixadas; build e smoke tests offline reproduzíveis; ausência de conflito de classes e regressão no perfil padrão; medir RAM e latência de startup; registrar incompatibilidades sem forçar upgrade.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/28

### #30 — Agentes tipados e grafos determinísticos
Prototipar Agent<I,O>, GraphAgent e pontos de interceptação se confirmados na versão; etapas Java puras para autorização, roteamento, deduplicação e recuperação; usar modelos somente quando necessário.

Critérios: Contratos tipados e testes offline com doubles; grafo limitado, timeout e cancelamento; contagem comprovada de zero chamadas de LLM para fluxo determinístico; comparar complexidade/manutenção contra implementação Java.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/30

### #34 — Checkpointing e execução durável: limites e recuperação
Prototipar CheckpointFeature e recuperação em laboratório sem efeitos externos reais; simular crash entre efeito e checkpoint, replay, paralelismo, retomada, cancelamento e mudança de versão. Comparar com WorkflowEngine e referências do AES.

Critérios: Testes reproduzíveis de crash/restart; distinguir replay de exactly-once; zero efeitos duplicados nas fixtures protegidas; documentar necessidade de idempotência, fencing, reconciliação e auditoria permanente; não criar segundo dono de continuação.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/34

### #35 — Interoperabilidade MCP/A2A e fronteiras de orquestração
Mapear interfaces com Central MCP Gateway, WorkflowEngine, AES, MCP Code Runtime e Git Authority Platform; avaliar A2A apenas em fixture isolada se suportado, sem substituir MCP nem expor endpoint público.

Critérios: Contratos de entrada/saída e matriz de responsabilidades; testes de identidade, autorização, isolamento, cancelamento e erros; nenhuma alteração em outros repositórios; ADR sobre onde a orquestração reside e se A2A é necessário.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/35

### #42 — Tool Search e integração conceitual com Gateway
Avaliar ToolSearchToolCallingAdvisor e índices Regex/Lucene/Vector/Decision, confirmar disponibilidade; comparar exposição completa e descoberta seletiva em fixture com catálogo representativo do Gateway.

Critérios: Filtrar por autorização antes de indexar/expor e revalidar na invocação; medir recall de ferramentas relevantes, tokens totais inclusive rodadas de descoberta, latência e falso negativo; zero ferramentas não autorizadas nos testes. Sem mudanças no Gateway; encaminhar proposta ao serviço dono. Relacionadas #33 #35.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/42

### #43 — Session API e compactação de contexto
Estudar Session API, persistência append-only, projeção/compactação, migração de ChatMemory se aplicável e diferença entre memória de sessão, conhecimento e estado operacional.

Critérios: Teste de retomada, serialização de chamadas concorrentes, perda de fatos críticos, isolamento e expiração; medir tokens/qualidade antes e depois; sem substituir checkpoints operacionais ou auditoria. Relacionadas #32 #34.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/43

### #48 — Agent Skills e carregamento sob demanda
Avaliar SkillsTool/Agent Utils e integração com skills existentes, seleção de instruções sob demanda, versionamento e confiança das fontes; distinguir habilidade de autorização.

Critérios: Fixtures com skills confiáveis e não confiáveis, path traversal, injeção, conflitos e revogação; medir tokens e qualidade; nenhuma execução fora do sandbox ou ampliação de permissão. Relacionadas #30 #35 e KE-M7-20.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/48

### #49 — ACP Harness Client
Avaliar projeto comunitário Spring AI ACP Harness Client/AcpHarnessAgent, confirmar versões e compatibilidade de executores; comparar com integração nativa Codex Goals e contratos AES/WorkflowEngine.

Critérios: Matriz de capacidades incluindo retomada, cancelamento, sandbox, cotas, sessão, evidência e fencing; fixture offline ou execução local autorizada; lacunas explícitas, sem pressupor paridade nem criar segundo dono de continuação. Relacionadas #34 #35.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/49

### #50 — Compatibilidade com Modern MCP
Avaliar mudanças de MCP no Spring AI 2.1, versões de protocolo, transporte, negociação de capacidades, lifecycle, autenticação e compatibilidade com Central MCP Gateway.

Critérios: Matriz de versões e testes em fixtures com clientes atuais, negociação, erros, cancelamento, identidade e isolamento; nenhum endpoint público novo ou alteração de Gateway; proposta encaminhada ao serviço dono. Relacionadas #35 e KE-M7-16.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/50

### #57 — Tool Call Limits e controle de execução
Verificar propriedades e semântica dos limites nativos Spring AI por turno, resolução de ferramentas e comportamento ao exceder; complementar com budgets globais por tarefa/sessão, risco e tempo.

Critérios: Testes de loop, chamadas paralelas, repetição entre turnos, timeout e cancelamento; zero execução fora da allowlist; efeito externo desconhecido exige reconciliação e não retry cego; limites do framework não substituem autorização/idempotência. Relacionadas #30 #33 #34 #42 #46.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/57

### #58 — Message Parts e interoperabilidade de sessões
Avaliar tipos de partes de mensagem e motivos de término conforme versão real; preservar ordem, correlação de chamadas/resultados e campos opacos somente quando disponibilizados pelo provedor.

Critérios: Round-trip de mensagens, falhas e tipos desconhecidos em fixtures; redaction e retenção; não armazenar raciocínio privado nem presumir portabilidade de estados opacos entre provedores; validar compatibilidade de retomada e contratos. Relacionadas #34 #43 #45 #49.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/58

### #59 — Advisors API e políticas transversais
Avaliar composição, ordem e escopo dos Advisors para recuperação, observabilidade, validação, orçamento, redaction e tool calling; manter políticas mandatórias também na fronteira autoritativa.

Critérios: Testes de ordem, streaming e chamadas síncronas, exceção, bypass, concorrência e retry; medir overhead; nenhum Advisor pode ampliar autorização ou liberar egress por falha; sem duplicar controles de Gateway/AES. Relacionadas #30 #31 #44 #45 #46.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/59
