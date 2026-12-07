## ADDED Requirements

### Requirement: GO exige evidências atuais e rastreáveis
O gate KE-M0 MUST retornar GO somente quando as evidências obrigatórias existirem, seus hashes forem válidos, estiverem vinculadas ao SHA avaliado e cobrirem revisão independente, recursos controlados e CI aprovado.

Os relatórios posteriores ao commit candidato MUST ser lidos de `.local/qualification/`, fora da árvore versionada, e referenciar o SHA do HEAD limpo. O holdout permanece versionado e seu hash é verificado contra a revisão.

#### Scenario: Revisão não independente ou ausente
- **WHEN** o manifesto de revisão não confirma revisão concluída por revisor distinto do autor e com hash de consultas correspondente
- **THEN** a decisão é NO_GO e o bloqueador é listado.

#### Scenario: Recursos observacionais
- **WHEN** a medição de recursos não declara escopo isolado/controlado ou não está vinculada ao SHA avaliado
- **THEN** o check de recursos falha e a decisão é NO_GO.

#### Scenario: Consumo incremental ou impacto de CI ausente
- **WHEN** o relatório não comprova RAM incremental dentro do limite, ou faltam cinco pares controlados e bem-sucedidos com ordens alternadas e impacto mediano de até 5%
- **THEN** a decisão é NO_GO.

#### Scenario: CI ausente ou de outro SHA
- **WHEN** o relatório de CI está ausente, incompleto, falho ou vinculado a outro SHA
- **THEN** a decisão é NO_GO.

#### Scenario: Benchmark histórico sem vínculo ao candidato
- **WHEN** não há relatório externo de métricas do benchmark associado ao SHA avaliado e ao hash do holdout, ou as métricas verificadas não atingem seus limites
- **THEN** a decisão é NO_GO, mesmo que a decisão histórica M5 seja GO.

### Requirement: Integridade dos trechos do holdout
O verificador de integridade MUST comparar os snapshots declarados no manifesto com a lista fixada do projeto e conferir os hashes dos trechos nos objetos Git correspondentes, sem expor o conteúdo. Essa verificação não comprova autenticidade dos arquivos de referência nem independência da revisão.
O gate de qualificação MUST executar essa verificação e bloquear GO quando ela falhar ou não puder ser concluída.

#### Scenario: Snapshot divergente
- **WHEN** a lista de snapshots do manifesto difere da lista fixada
- **THEN** a verificação de integridade falha.

### Requirement: Relatório do gate explica cada decisão
O gate MUST incluir resultado separado para decisão de benchmark, revisão, recursos, CI e integridade de artefatos, com blockers específicos e determinísticos.

#### Scenario: Todos os requisitos satisfeitos
- **WHEN** todas as evidências passam as validações para o mesmo SHA
- **THEN** a decisão é GO e todos os checks aparecem como PASS.
