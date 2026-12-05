## ADDED Requirements

### Requirement: Holdout independente
A decisão GO/NO-GO SHALL ser calculada sobre um holdout independente do conjunto de desenvolvimento, revisado por um agente distinto do que ajustou os algoritmos avaliados.

#### Scenario: Holdout reutilizado como desenvolvimento
- **WHEN** o conjunto usado na decisão final é o mesmo usado para ajustar pesos/algoritmos
- **THEN** a decisão é inválida e permanece NO_GO até que um holdout independente seja fixado.

### Requirement: Decisão determinística sem gate humano
A decisão GO/NO-GO SHALL ser calculada automaticamente a partir das métricas definidas em `docs/BENCHMARK.md`, sem exigir aprovação humana.

#### Scenario: Evidência insuficiente
- **WHEN** uma ou mais métricas obrigatórias não possuem evidência verificável ligada ao SHA avaliado
- **THEN** a decisão é NO_GO, independentemente de qualquer outra métrica atingir a meta.

### Requirement: Adoção mínima necessária
O sistema SHALL preferir a estratégia lexical se a estratégia híbrida não atingir a meta de ganho sobre o custo adicional de recursos.

#### Scenario: Híbrido sem ganho suficiente
- **WHEN** o ganho híbrido medido é inferior à meta definida sobre o lexical
- **THEN** a decisão recomenda adoção lexical, não híbrida, mesmo que o vetorial isolado tenha métricas superiores.
