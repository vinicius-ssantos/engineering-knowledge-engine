## Why
O CI atual (`fundacao.yml`) compila e testa com JDK 25 mas o projeto usa JDK 21 localmente. Não há: (1) Dependabot para atualização automática de dependências; (2) varredura de vulnerabilidades de dependências; (3) matrix de JDK para garantir compatibilidade com JDK 21 e 25; (4) pinagem de versão do `mvnw` wrapper.

## What Changes
- Adicionar `.github/dependabot.yml` para Maven com `schedule.interval: weekly`, abrindo PRs automáticos para atualizações de dependências.
- Adicionar job `security-scan` ao workflow usando `actions/dependency-review-action` (nativo do GitHub, sem custo) que bloqueia merge em vulnerabilidades CVSS >= 7.
- Adicionar matrix de JDK: `java-version: ['21', '25']` no job existente.
- Separar `permissions: contents: read` já existente; adicionar `security-events: write` para o scan.
- Adicionar `cache: 'maven'` ao `setup-java` para reduzir tempo de build (~30s de ganho).

## Impact
Dependabot cria PRs automaticamente — requer workflow de aprovação. Matrix dobra o tempo de CI (2×1min = 2min). Security scan adiciona ~30s. `dependency-review-action` requer GitHub Advanced Security (disponível em repos públicos sem custo). Sem mudança no código Java.
