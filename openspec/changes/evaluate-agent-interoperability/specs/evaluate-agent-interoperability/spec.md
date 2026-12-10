## ADDED Requirements

### Requirement: KE-28 Laboratório de compatibilidade Spring AI Agent
O Knowledge Engine SHALL satisfazer o escopo de #28 nesta change: Verificar coordenadas e disponibilidade reais da versão experimental 0.8.0; Java 21, Boot 4.2, Spring AI 2.1, Maven, Ollama e testes offline. Isolar via módulo/perfil experimental, sem dependência no caminho padrão.

#### Scenario: Qualificação de KE-28
- **WHEN** o escopo de #28 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Árvore de dependências e versões fixadas; build e smoke tests offline reproduzíveis; ausência de conflito de classes e regressão no perfil padrão; medir RAM e latência de startup; registrar incompatibilidades sem forçar upgrade.

### Requirement: KE-30 Agentes tipados e grafos determinísticos
O Knowledge Engine SHALL satisfazer o escopo de #30 nesta change: Prototipar Agent<I,O>, GraphAgent e pontos de interceptação se confirmados na versão; etapas Java puras para autorização, roteamento, deduplicação e recuperação; usar modelos somente quando necessário.

#### Scenario: Qualificação de KE-30
- **WHEN** o escopo de #30 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Contratos tipados e testes offline com doubles; grafo limitado, timeout e cancelamento; contagem comprovada de zero chamadas de LLM para fluxo determinístico; comparar complexidade/manutenção contra implementação Java.

### Requirement: KE-34 Checkpointing e execução durável: limites e recuperação
O Knowledge Engine SHALL satisfazer o escopo de #34 nesta change: Prototipar CheckpointFeature e recuperação em laboratório sem efeitos externos reais; simular crash entre efeito e checkpoint, replay, paralelismo, retomada, cancelamento e mudança de versão. Comparar com WorkflowEngine e referências do AES.

#### Scenario: Qualificação de KE-34
- **WHEN** o escopo de #34 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes reproduzíveis de crash/restart; distinguir replay de exactly-once; zero efeitos duplicados nas fixtures protegidas; documentar necessidade de idempotência, fencing, reconciliação e auditoria permanente; não criar segundo dono de continuação.

### Requirement: KE-35 Interoperabilidade MCP/A2A e fronteiras de orquestração
O Knowledge Engine SHALL satisfazer o escopo de #35 nesta change: Mapear interfaces com Central MCP Gateway, WorkflowEngine, AES, MCP Code Runtime e Git Authority Platform; avaliar A2A apenas em fixture isolada se suportado, sem substituir MCP nem expor endpoint público.

#### Scenario: Qualificação de KE-35
- **WHEN** o escopo de #35 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Contratos de entrada/saída e matriz de responsabilidades; testes de identidade, autorização, isolamento, cancelamento e erros; nenhuma alteração em outros repositórios; ADR sobre onde a orquestração reside e se A2A é necessário.

### Requirement: KE-42 Tool Search e integração conceitual com Gateway
O Knowledge Engine SHALL satisfazer o escopo de #42 nesta change: Avaliar ToolSearchToolCallingAdvisor e índices Regex/Lucene/Vector/Decision, confirmar disponibilidade; comparar exposição completa e descoberta seletiva em fixture com catálogo representativo do Gateway.

#### Scenario: Qualificação de KE-42
- **WHEN** o escopo de #42 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Filtrar por autorização antes de indexar/expor e revalidar na invocação; medir recall de ferramentas relevantes, tokens totais inclusive rodadas de descoberta, latência e falso negativo; zero ferramentas não autorizadas nos testes. Sem mudanças no Gateway; encaminhar proposta ao serviço dono. Relacionadas #33 #35.

### Requirement: KE-43 Session API e compactação de contexto
O Knowledge Engine SHALL satisfazer o escopo de #43 nesta change: Estudar Session API, persistência append-only, projeção/compactação, migração de ChatMemory se aplicável e diferença entre memória de sessão, conhecimento e estado operacional.

#### Scenario: Qualificação de KE-43
- **WHEN** o escopo de #43 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Teste de retomada, serialização de chamadas concorrentes, perda de fatos críticos, isolamento e expiração; medir tokens/qualidade antes e depois; sem substituir checkpoints operacionais ou auditoria. Relacionadas #32 #34.

### Requirement: KE-48 Agent Skills e carregamento sob demanda
O Knowledge Engine SHALL satisfazer o escopo de #48 nesta change: Avaliar SkillsTool/Agent Utils e integração com skills existentes, seleção de instruções sob demanda, versionamento e confiança das fontes; distinguir habilidade de autorização.

#### Scenario: Qualificação de KE-48
- **WHEN** o escopo de #48 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Fixtures com skills confiáveis e não confiáveis, path traversal, injeção, conflitos e revogação; medir tokens e qualidade; nenhuma execução fora do sandbox ou ampliação de permissão. Relacionadas #30 #35 e KE-M7-20.

### Requirement: KE-49 ACP Harness Client
O Knowledge Engine SHALL satisfazer o escopo de #49 nesta change: Avaliar projeto comunitário Spring AI ACP Harness Client/AcpHarnessAgent, confirmar versões e compatibilidade de executores; comparar com integração nativa Codex Goals e contratos AES/WorkflowEngine.

#### Scenario: Qualificação de KE-49
- **WHEN** o escopo de #49 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Matriz de capacidades incluindo retomada, cancelamento, sandbox, cotas, sessão, evidência e fencing; fixture offline ou execução local autorizada; lacunas explícitas, sem pressupor paridade nem criar segundo dono de continuação. Relacionadas #34 #35.

### Requirement: KE-50 Compatibilidade com Modern MCP
O Knowledge Engine SHALL satisfazer o escopo de #50 nesta change: Avaliar mudanças de MCP no Spring AI 2.1, versões de protocolo, transporte, negociação de capacidades, lifecycle, autenticação e compatibilidade com Central MCP Gateway.

#### Scenario: Qualificação de KE-50
- **WHEN** o escopo de #50 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Matriz de versões e testes em fixtures com clientes atuais, negociação, erros, cancelamento, identidade e isolamento; nenhum endpoint público novo ou alteração de Gateway; proposta encaminhada ao serviço dono. Relacionadas #35 e KE-M7-16.

### Requirement: KE-57 Tool Call Limits e controle de execução
O Knowledge Engine SHALL satisfazer o escopo de #57 nesta change: Verificar propriedades e semântica dos limites nativos Spring AI por turno, resolução de ferramentas e comportamento ao exceder; complementar com budgets globais por tarefa/sessão, risco e tempo.

#### Scenario: Qualificação de KE-57
- **WHEN** o escopo de #57 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes de loop, chamadas paralelas, repetição entre turnos, timeout e cancelamento; zero execução fora da allowlist; efeito externo desconhecido exige reconciliação e não retry cego; limites do framework não substituem autorização/idempotência. Relacionadas #30 #33 #34 #42 #46.

### Requirement: KE-58 Message Parts e interoperabilidade de sessões
O Knowledge Engine SHALL satisfazer o escopo de #58 nesta change: Avaliar tipos de partes de mensagem e motivos de término conforme versão real; preservar ordem, correlação de chamadas/resultados e campos opacos somente quando disponibilizados pelo provedor.

#### Scenario: Qualificação de KE-58
- **WHEN** o escopo de #58 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Round-trip de mensagens, falhas e tipos desconhecidos em fixtures; redaction e retenção; não armazenar raciocínio privado nem presumir portabilidade de estados opacos entre provedores; validar compatibilidade de retomada e contratos. Relacionadas #34 #43 #45 #49.

### Requirement: KE-59 Advisors API e políticas transversais
O Knowledge Engine SHALL satisfazer o escopo de #59 nesta change: Avaliar composição, ordem e escopo dos Advisors para recuperação, observabilidade, validação, orçamento, redaction e tool calling; manter políticas mandatórias também na fronteira autoritativa.

#### Scenario: Qualificação de KE-59
- **WHEN** o escopo de #59 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Testes de ordem, streaming e chamadas síncronas, exceção, bypass, concorrência e retry; medir overhead; nenhum Advisor pode ampliar autorização ou liberar egress por falha; sem duplicar controles de Gateway/AES. Relacionadas #30 #31 #44 #45 #46.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
