## ADDED Requirements

### Requirement: Integração opt-in sem superfície nova
A integração SHALL ser habilitada apenas por opt-in explícito de cada consumidor, reaproveitando os servidores Gateway/Repo Research MCP existentes, sem criar nova superfície pública.

#### Scenario: Consumidor sem opt-in
- **WHEN** um consumidor não habilitou explicitamente a integração
- **THEN** o motor de conhecimento não é consultado para esse consumidor.

### Requirement: Fallback garantido
O sistema SHALL preservar o comportamento existente (fetch GitHub) quando o motor de conhecimento estiver indisponível, não qualificado ou dar erro.

#### Scenario: Motor de conhecimento indisponível
- **WHEN** o motor de conhecimento não responde dentro do limite configurado
- **THEN** a consulta recai automaticamente no caminho existente, sem falha visível ao consumidor final.

### Requirement: Autorização sem ampliação de escopo
A integração SHALL propagar apenas a autorização já concedida pela API de contexto (KE-M3); SHALL NOT conceder acesso adicional por meio da integração MCP.
