## Why
A recuperação híbrida (KE-M2) ainda não expõe uma API de contexto com autorização por identidade. Sem isso, qualquer integração (KE-M4) arriscaria vazar conteúdo não autorizado, segredos ou dados não confiáveis sem controle de egress ou auditoria.

## What Changes
- Expor API de contexto que recebe identidade do solicitante e aplica autorização por escopo de repositório/documento antes de retornar qualquer resultado.
- Excluir segredos do índice e da resposta (reuso do scan Gitleaks já usado em KE-M0, aplicado também ao pipeline de resposta).
- Marcar e isolar dados não confiáveis (conteúdo de terceiros, não revisado) para que não sejam tratados como instrução por consumidores.
- Aplicar limites de taxa, tamanho de resposta e exclusões, com auditoria de cada consulta (identidade, escopo, resultado, timestamp).
- Garantir fail-closed: autorização desconhecida ou indeterminada SHALL negar a resposta, nunca permitir por omissão.

## Impact
Depende da qualificação de KE-M2 (indexação híbrida versionada e procedência), hoje não implementada. Esta API não concede autoridade: é somente recuperação de contexto, nunca execução de ação. Testes negativos (acesso indevido, revogação, injeção, egress) exigem o índice híbrido de M2 funcionando; sem ele, esta change permanece em especificação.
