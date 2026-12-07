## 1. Flyway setup
- [ ] Adicionar ao `pom.xml`: `org.flywaydb:flyway-core` e `org.flywaydb:flyway-database-postgresql` (versão gerenciada pelo Spring Boot BOM).
- [ ] Criar `src/main/resources/db/migration/V1__initial_schema.sql` com conteúdo idêntico ao `schema.sql` atual.
- [ ] Manter `schema.sql` original como referência, adicionar comentário indicando que Flyway é o mecanismo oficial.

## 2. Configuração
- [ ] Em `application.properties`: `spring.flyway.enabled=false` (desativo por default).
- [ ] Em `PgVectorConfig` (`@Profile("recuperacao-pgvector")`): criar bean `FlywayMigrationInitializer` ou ativar via `spring.flyway.enabled=true` condicionalmente.
- [ ] Adicionar `spring.flyway.baseline-on-migrate=true` e `spring.flyway.baseline-version=1`.
- [ ] Adicionar `spring.flyway.locations=classpath:db/migration`.

## 3. CI
- [ ] Verificar que testes offline (`mvnw test` sem `KE_DSN`) continuam passando com Flyway desativado.
- [ ] Verificar que testes de integração (`@EnabledIfEnvironmentVariable`) continuam aplicando schema via Flyway.

## 4. Documentação
- [ ] Atualizar `README.md`: remover instrução de `psql ... -f schema.sql` e substituir por "Flyway aplica automaticamente ao iniciar com profile `recuperacao-pgvector`".
- [ ] Atualizar `KNOWLEDGE.md` Gotchas removendo menção ao schema manual.
