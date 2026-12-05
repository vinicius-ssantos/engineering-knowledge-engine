## ADDED Requirements

### Requirement: Autorização fail-closed
A API de contexto SHALL negar a resposta sempre que a autorização do solicitante for desconhecida, indeterminada ou não puder ser verificada.

#### Scenario: Autorização indeterminada
- **WHEN** o serviço de autorização não responde ou retorna estado ambíguo
- **THEN** a API nega a consulta, sem retornar conteúdo parcial.

### Requirement: Sem concessão de autoridade
A API de contexto SHALL apenas recuperar contexto; SHALL NOT conceder autoridade de execução a nenhum consumidor.

#### Scenario: Consumidor tenta usar contexto como autorização
- **WHEN** um consumidor tenta usar um resultado de contexto para justificar uma ação privilegiada
- **THEN** a API não fornece nenhum sinal de autorização; a decisão de autorização permanece fora do escopo desta API.

### Requirement: Dados não confiáveis marcados
Toda resposta SHALL marcar explicitamente trechos de dados não confiáveis (conteúdo de terceiros não revisado), distinguindo-os de conteúdo normativo revisado.

#### Scenario: Resposta mista
- **WHEN** uma resposta combina conteúdo normativo revisado e conteúdo não confiável
- **THEN** cada trecho é anotado com sua classificação de confiança.

### Requirement: Auditoria sem segredos
Cada consulta SHALL ser auditada (identidade, escopo, resultado, timestamp) sem registrar segredos ou conteúdo sensível na trilha de auditoria.
