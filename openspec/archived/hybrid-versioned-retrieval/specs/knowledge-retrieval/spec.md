## ADDED Requirements

### Requirement: Indexação incremental por commit
O índice SHALL ser atualizado incrementalmente a partir de diffs de Git, sem reindexar o corpus completo a cada mudança.

#### Scenario: Arquivo alterado
- **WHEN** um arquivo indexado é alterado em um novo commit
- **THEN** apenas os chunks afetados são reprocessados e os antigos são substituídos.

### Requirement: Invalidação e revogação
O índice SHALL remover da recuperação qualquer fonte excluída, arquivada ou explicitamente revogada.

#### Scenario: Fonte removida
- **WHEN** um arquivo indexado é removido do repositório
- **THEN** seus chunks deixam de ser retornados em consultas subsequentes.

#### Scenario: Fonte revogada
- **WHEN** uma fonte é marcada como revogada
- **THEN** a recuperação exclui essa fonte mesmo que o conteúdo ainda exista no repositório.

### Requirement: Fusão híbrida RRF
A recuperação híbrida SHALL combinar rankings lexical e vetorial via RRF configurável, com parâmetros fixados antes de qualquer avaliação independente.

#### Scenario: Consulta híbrida
- **WHEN** uma consulta é executada em modo híbrido
- **THEN** o resultado combina os rankings lexical e vetorial segundo o k de RRF configurado, sem alteração de pesos pós-avaliação.
