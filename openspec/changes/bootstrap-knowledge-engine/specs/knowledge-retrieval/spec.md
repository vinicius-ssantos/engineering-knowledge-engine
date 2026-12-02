## ADDED Requirements

### Requirement: Recuperação com escopo
O serviço SHALL negar recuperação fora do escopo de repositórios autorizado ao solicitante autenticado.

#### Scenario: Repositório não autorizado
- **WHEN** uma consulta solicita um repositório não autorizado
- **THEN** nenhum conteúdo ou metadado de existência desse repositório é retornado.

### Requirement: Procedência verificável
Cada trecho retornado SHALL identificar repositório, commit imutável, caminho e intervalo de linhas.

#### Scenario: Snapshot obsoleto
- **WHEN** uma fonte é revogada ou sua atualidade não pode ser verificada
- **THEN** a recuperação exclui a fonte.

### Requirement: Operação limitada
O serviço SHALL impor limites de consulta, saída e recursos de indexação.

#### Scenario: Pressão de recursos
- **WHEN** a indexação excede o limite configurado
- **THEN** a ingestão pausa sem interromper serviços existentes.

### Requirement: Qualificação autônoma
O projeto SHALL exigir evidências técnicas verificáveis para avanço, sem aprovação humana obrigatória.

#### Scenario: Evidência insuficiente
- **WHEN** um gate técnico falha ou a evidência do SHA é insuficiente
- **THEN** a etapa permanece não qualificada sem solicitar aprovação humana como substituto.
