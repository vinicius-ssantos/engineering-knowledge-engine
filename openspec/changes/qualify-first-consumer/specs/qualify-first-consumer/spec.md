## ADDED Requirements

### Requirement: KE-94 Empacotar serviço operacional local e diagnóstico de saúde
O Knowledge Engine SHALL satisfazer o escopo de #94 nesta change: Entregar execução reprodutível com configuração externa, migrações, perfis, readiness/liveness, diagnóstico de índice/modelo, limites de recursos, timeout, backup/restore e runbook. Opt-in; sem instalar serviços compartilhados sem autorização.

#### Scenario: Qualificação de KE-94
- **WHEN** o escopo de #94 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Smoke test em ambiente limpo JDK21 e stack fixada; indisponibilidade DB/Ollama sinalizada; restore testado; telemetria sanitizada e limites de RAM/VRAM medidos; não reportar ready quando geração inválida; desligamento/rollback documentados.

### Requirement: KE-95 Integrar primeiro consumidor real via Repo Research/AES
O Knowledge Engine SHALL satisfazer o escopo de #95 nesta change: Selecionar piloto autorizado (Repo Research existente ou consumidor AES, sem presumir acesso), adaptar contrato de contexto com proveniência e status de frescor, feature flag e fallback explicitamente degradado. Não criar nova superfície MCP pública por padrão.

#### Scenario: Qualificação de KE-95
- **WHEN** o escopo de #95 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: E2E real consumidor→Gateway/fronteira→KE→contexto usado em tarefa, identidade e escopo verificados, correlação e telemetria; flag off/on, timeout, falha, negação e rollback; nenhuma alegação de integração se somente mock; mudanças em outro repo apenas autorizadas.

### Requirement: KE-96 Qualificar baseline Java e piloto operacional
O Knowledge Engine SHALL satisfazer o escopo de #96 nesta change: Executar protocolo #80/#87 em corpus autorizado, preservando histórico; estabelecer manifesto evidências, gates automáticos e SLOs; corrigir README de resultados históricos/estimados. Definir mínimo de operação antes de expor funcionalidades superiores.

#### Scenario: Qualificação de KE-96
- **WHEN** o escopo de #96 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Reprodução lexical/vetorial/híbrida por trecho e tarefa, p95 por estratégia, custo e recursos, testes independentes e isolamento; comparar sem KE vs piloto; publicar GO/NO-GO/ADIAR no SHA exato; ausência de execução real é NOT_TESTED; nenhuma adoção se falha crítica.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
