## ADDED Requirements

### Requirement: KE-27 OpenSpec, ADRs e inventário de capacidades
O Knowledge Engine SHALL satisfazer o escopo de #27 nesta change: Definir a change `evaluate-spring-ai-agent-integration`, escopo, modelo de ameaças, fronteiras de responsabilidade e matriz adotar/experimentar/adiar. Fixar referências upstream, licença, maturidade e versões; comparar com Java convencional e ADR 0001 do AES.

#### Scenario: Qualificação de KE-27
- **WHEN** o escopo de #27 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: OpenSpec strict válido; ADRs registram alternativas, rollback e não adoção em produção; roadmap atualizado; dependências das issues e critérios de aceitação vinculados ao SHA.

### Requirement: KE-29 Baseline e protocolo de benchmark A/B/C
O Knowledge Engine SHALL satisfazer o escopo de #29 nesta change: Fixar corpus, consultas, SHA, ground truth e modelos/configuração. Comparar A RAG atual, B adaptativo Java, C adaptativo Spring AI Agent; incluir consultas de código, ADR, bug, OpenSpec e multi-repo.

#### Scenario: Qualificação de KE-29
- **WHEN** o escopo de #29 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Reproduzir baseline reportado de Recall@10 92% e p95 264 ms ou justificar diferença; medir MRR, Recall@10, p50/p95, tokens de contexto/remotos, chamadas, RAM, qualidade e erros; mesma carga e critérios para A/B/C; sem inventar dados ausentes.

### Requirement: KE-61 Testcontainers e testes reais de integração
O Knowledge Engine SHALL satisfazer o escopo de #61 nesta change: Avaliar integração de testes Spring AI/Testcontainers com PostgreSQL/pgvector, Ollama e doubles; fixar imagens/digests e modelos, separar testes offline dos dependentes de recursos.

#### Scenario: Qualificação de KE-61
- **WHEN** o escopo de #61 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Reproduzir consulta vetorial e seleção por SHA, concorrência, falha de DB/modelo, isolamento e regressão; execução limitada por recursos, sem rede externa por padrão, cleanup; evidência CI no SHA exato e documentação de reprodução; não declarar teste executado se infraestrutura indisponível. Relacionadas #28 #29 #39 #46 #36.

### Requirement: KE-80 Reconciliar baseline, evidências e gate de qualificação Java
O Knowledge Engine SHALL reconciliar os artefatos de benchmark com a implementacao Java, verificar revisao, politica e recursos, e reproduzir resultados comparaveis antes de emitir GO. O historico deve ser preservado e a evidência antiga nao substitui qualificacao atual.

#### Scenario: Qualificação de KE-80
- **WHEN** o escopo de #80 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Comparar manifesto e SHA dos artefatos, esquema de métricas, estratégia, ambiente, dados e código; uma política versionada para cada decisão, não aceitar artefato fora de escopo ou ausente; distinguir execução real, fixture, NOT_TESTED e histórico. Reproduzir lexical/vetorial/híbrido por trecho e tarefa no Java com PostgreSQL real; p95 por estratégia, intervalo de incerteza e holdout fixado; testar JSON adulterado, NaN/ausente, limiares divergentes, medição de recurso obsoleta/múltipla, M6 TTL/opt-in/exclusões e negativa de egress; reconciliar revisão independente e tratamento de dados pessoais com governança sem gate humano obrigatório (excluir conteúdo não qualificável). GO somente com evidência atual, rollback de mudança no gate sem apagar histórico. Relacionadas #29 #36 #39 #46 #61 #66 #79.

### Requirement: KE-81 Qualificação contínua de versões e contratos Spring AI
O Knowledge Engine SHALL satisfazer o escopo de #81 nesta change: Monitorar releases oficiais, BOM, changelog, advisories, milestones e PRs upstream; 2.1.0 é estável em 10/12/2026; 2.1.1 tem previsão 17/12, não é GA. Acompanhar PRs #7558 (consultas duplicadas), #7556 (ordem de junção), #7561 (streaming estruturado), #7565 (replay de texto aumentado) do upstream. Não assumir merge ou inclusão em release.

#### Scenario: Qualificação de KE-81
- **WHEN** o escopo de #81 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Manifesto de dependências/versões e origem; matriz JDK 21/25 e Boot/BOM; fixture de regressão para cada contrato, APIs depreciadas, dependências transitivas/SBOM, teste offline e integração opt-in; comparação baseline vs candidato com qualidade/latência/recursos, rollback BOM; não atualizar produção automaticamente, nem instalar snapshots no caminho padrão. GO por release somente após CI e testes de contrato no SHA exato. Relacionadas #27 #28 #45 #53 #58 #61.

### Requirement: KE-87 Benchmark de produtividade real dos agentes com e sem Knowledge Engine
O Knowledge Engine SHALL satisfazer o escopo de #87 nesta change: Recall isolado não mede produtividade. Criar protocolo de tarefas de engenharia inspirado em SWE-bench (não usar leaderboard público como evidência local; limitações de contaminação e testes fracos). Comparar sem KE, KE baseline corrigido e KE candidato com mesmo agente/modelo/orçamento, snapshots isolados e testes independentes; usar corpus sintético ou explicitamente autorizado, separar holdout de memória de tarefas anteriores.

#### Scenario: Qualificação de KE-87
- **WHEN** o escopo de #87 for executado no ambiente autorizado com as precondições satisfeitas
- **THEN** a validação SHALL demonstrar os seguintes critérios, registrando PASS, FAIL, BLOCKED ou NOT_TESTED com evidência: Mínimo piloto proposto de 12 tarefas estratificadas (bug, teste, mudança, análise de impacto), repetir com sementes quando aplicável, registrar conclusão validada por testes e requisitos, tokens totais/cached/desconhecidos, chamadas, tempo, intervenções, regressões e custo; contrabalançar ordem, impedir acesso à solução ou testes ocultos e usar comparação pareada com incerteza. Sem modelos pagos sem autorização; local/doubles onde aplicável, marcar NÃO TESTADO se não houver inferência real. GO por ganho incremental medido sem regressão de qualidade ou segurança, limiares pré-registrados; rollback desligar KE candidato. Dependências #29 #33 #36 #44 #78 #80.

### Requirement: Governança autônoma e evidência da change
A change SHALL permitir decisões e alterações de design, especificações, código e testes por IA autorizada, sem gate humano obrigatório, preservando autorização, escopo, orçamento e controles técnicos. A qualificação SHALL usar evidências reais e critérios pré-registrados.

#### Scenario: Decisão técnica por agente autorizado
- **WHEN** a IA avaliar uma alternativa ou revisão de implementação
- **THEN** registrar justificativa, testes, revisão automatizada, SHA e decisão GO, NO-GO ou ADIAR; nenhuma aprovação humana é requisito.

#### Scenario: Falha técnica ou escopo não autorizado
- **WHEN** a validação falhar, a evidência estiver ausente ou a autorização for insuficiente
- **THEN** sinalizar o bloqueio específico, preservar rollback e continuar somente trabalho independente autorizado; não declarar aprovação nem contornar o controle.
