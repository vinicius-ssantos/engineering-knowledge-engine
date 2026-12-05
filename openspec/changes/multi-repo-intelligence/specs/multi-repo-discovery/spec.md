## ADDED Requirements

### Requirement: Expansão condicional a GO explícito
A expansão de escopo para código, issues, PRs e relações estruturais SHALL ocorrer somente após decisão GO explícita e verificável de KE-M5.

#### Scenario: KE-M5 ainda não decidiu GO
- **WHEN** KE-M5 não registrou uma decisão GO verificável
- **THEN** nenhuma tarefa de implementação desta expansão avança além da especificação.

### Requirement: Modelo de ameaças específico
Cada novo tipo de conteúdo incorporado (código, issues, PRs, relações estruturais) SHALL possuir modelo de ameaças próprio antes da ingestão.

#### Scenario: Novo tipo de conteúdo sem modelo de ameaças
- **WHEN** um tipo de conteúdo ainda não possui modelo de ameaças registrado
- **THEN** esse tipo de conteúdo não é ingerido.

### Requirement: Evidência de valor incremental
A expansão SHALL ser adotada apenas com evidência mensurável de valor incremental sobre o escopo já qualificado (documentação).

#### Scenario: Sem evidência de valor
- **WHEN** não há medição de ganho mensurável para tarefas multirrepositório
- **THEN** a expansão não é adotada, independentemente de estar tecnicamente disponível.
