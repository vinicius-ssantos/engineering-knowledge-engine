## ADDED Requirements

### Requirement: Ingestão reproduzível
O protótipo SHALL ingerir snapshots imutáveis do corpus autorizado por meio de um pipeline reproduzível (chunking determinístico, embedding versionado, upsert idempotente em pgvector).

#### Scenario: Reingestão do mesmo snapshot
- **WHEN** o mesmo snapshot é ingerido novamente
- **THEN** o conjunto de vetores resultante é idêntico, sem duplicação de chunks.

### Requirement: Recuperação isolada
O protótipo SHALL operar isolado de qualquer consumidor operacional, sem expor endpoint público nem substituir integrações existentes.

#### Scenario: Tentativa de uso por consumidor externo
- **WHEN** um serviço fora do escopo do protótipo tenta consumir a recuperação
- **THEN** o acesso é negado, pois o protótipo não expõe superfície operacional.

### Requirement: Medição de recursos
O protótipo SHALL registrar RAM, VRAM e latência de ingestão e consulta como evidência ligada ao SHA antes de qualificar KE-M1 como concluído.

#### Scenario: Evidência de recursos ausente
- **WHEN** não há medição de RAM/VRAM/latência disponível para o SHA avaliado
- **THEN** KE-M1 permanece não qualificado (NO_GO), sem avanço para KE-M2.
