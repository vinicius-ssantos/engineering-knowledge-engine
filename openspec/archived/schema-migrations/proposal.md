## Why
O schema atual (`src/main/resources/db/schema.sql`) é aplicado manualmente com `psql ... -f schema.sql`. Isso é frágil: sem controle de versão do schema, adicionar colunas (como `fts_lang` proposto na change `multilang-fts`) requer documentar comandos ALTER TABLE ad-hoc, sem garantia de que todos os ambientes (dev, CI, produção) estão em sincronia.

## What Changes
- Adicionar Flyway ao projeto (`flyway-core` já incluso transitivamente pelo Spring Boot — apenas ativar).
- Converter `schema.sql` para `V1__initial_schema.sql` em `src/main/resources/db/migration/`.
- Configurar Flyway para rodar apenas com profile `recuperacao-pgvector` ativo (evitar falha em modo offline).
- Futuras changes de schema (fts_lang, ke_evaluation) usam `V2__...sql`, `V3__...sql`.
- Adicionar `spring.flyway.baseline-on-migrate=true` para ambientes com schema pré-existente (como o `ke-m1-pgvector` local que já tem `fonte_chunk`).

## Impact
Flyway cria tabela `flyway_schema_history` no banco. Primeira execução com `baseline-on-migrate=true` não recria o schema existente, apenas registra a baseline. Sem mudança nos testes offline (Flyway desativado sem `KE_DSN`).
