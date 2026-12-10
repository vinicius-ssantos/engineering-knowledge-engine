## ADDED Requirements

### Requirement: Delegação de investigação independente de provedor
O KE SHALL solicitar investigações somente leitura por contrato versionado ao runtime existente, preservando autorização e orçamento externos.

#### Scenario: Runtime ou escopo indisponível
- **WHEN** o runtime não estiver disponível ou a autorização não puder ser confirmada
- **THEN** retornar estado explícito sem despacho ou fallback não autorizado.

### Requirement: Adaptadores de agente qualificados
O runtime SHALL selecionar apenas adaptadores admitidos e qualificados, com capacidades, sandbox e uso documentados, sem incorporar SDK de agente ao núcleo Java.

#### Scenario: Provedor incompatível
- **WHEN** um adaptador não satisfizer capacidade, isolamento ou autenticação requerida
- **THEN** negar a opção ou escolher alternativa já qualificada e autorizada.

### Requirement: Escalonamento limitado e econômico
O KE SHALL privilegiar recuperação determinística e inferência simples, escalonando somente por insuficiência demonstrada e admissão externa, com prazo, orçamento, dedup e profundidade globais.

#### Scenario: Orçamento ausente ou esgotado
- **WHEN** grant, telemetria exigida ou orçamento estiver ausente, expirado ou esgotado
- **THEN** retornar insuficiência ou negação sem nova chamada paga.

### Requirement: Promoção verificável de conhecimento
O KE SHALL validar claims, fontes, revisão, hash, escopo e validade antes de promover resultados de agentes; memória e cache SHALL respeitar revogação e isolamento.

#### Scenario: Evidência falsa ou revogada
- **WHEN** uma conclusão não tiver suporte verificável ou a fonte estiver revogada
- **THEN** rejeitar promoção e registrar lacuna ou contradição sem divulgar conteúdo negado.

### Requirement: Qualificação incremental autônoma
A extensão SHALL ser avaliada por benchmark pré-registrado contra alternativas simples, com custo total, qualidade, evidências e rollback, por IA autorizada sem gate humano obrigatório.

#### Scenario: Ganho não comprovado
- **WHEN** resultados forem insuficientes ou controles técnicos falharem
- **THEN** registrar NO-GO, ADIAR ou bloqueio específico, preservar recuperação convencional e não declarar produtividade ou aprovação inexistente.
