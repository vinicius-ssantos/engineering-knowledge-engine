## 1. Dependabot
- [ ] Criar `.github/dependabot.yml`:
  ```yaml
  version: 2
  updates:
    - package-ecosystem: maven
      directory: /
      schedule:
        interval: weekly
      open-pull-requests-limit: 5
    - package-ecosystem: github-actions
      directory: /
      schedule:
        interval: weekly
  ```

## 2. Matrix de JDK
- [ ] Atualizar `fundacao.yml`: adicionar `strategy.matrix.java: ['21', '25']` e usar `${{ matrix.java }}` em `java-version`.
- [ ] Adicionar `cache: 'maven'` ao `setup-java` step.

## 3. Security scan
- [ ] Adicionar job `security`:
  ```yaml
  security:
    runs-on: ubuntu-latest
    permissions:
      contents: read
      security-events: write
    steps:
      - uses: actions/checkout@...
      - uses: actions/dependency-review-action@...
        with:
          fail-on-severity: high
  ```
- [ ] Executar apenas em `pull_request` (não em push para main — onde já está mergeado).

## 4. Evidência
- [ ] Confirmar que CI passa em ambas as versões de JDK (49 run, 0 fail em cada).
- [ ] Confirmar que dependency-review não reporta CVEs nas dependências atuais.
