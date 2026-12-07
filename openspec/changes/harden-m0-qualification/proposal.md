# Endurecer o gate de qualificação KE-M0

## Problema

O gate Java atual pode retornar GO validando apenas métricas de KE-M5 e campos superficiais de uma medição antiga. Ele não confere revisão independente, hashes, escopo de recursos ou CI vinculado ao SHA avaliado.

## Mudança

- Fazer o gate KE-M0 exigir evidência íntegra de holdout e revisão independente.
- Rejeitar medições observacionais compartilhadas como qualificação de recursos.
- Exigir relatório de CI no SHA candidato com todos os jobs obrigatórios aprovados.
- Retornar NO_GO e listar cada bloqueador quando a evidência estiver ausente, inconsistente ou fora do escopo.

## Impacto

O gate atual deverá retornar NO_GO até que as evidências faltantes sejam produzidas. Nenhuma aprovação humana é introduzida.
