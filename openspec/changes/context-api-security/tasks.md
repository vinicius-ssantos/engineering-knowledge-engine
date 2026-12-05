## 1. API e autorização
- [ ] Definir contrato da API de contexto (identidade do solicitante obrigatória, escopo explícito) — **bloqueado**: depende do índice híbrido de KE-M2.
- [ ] Implementar autorização por identidade/escopo com fail-closed em caso de autorização desconhecida.
- [ ] Integrar exclusão de segredos (Gitleaks ou equivalente) ao pipeline de resposta, não só à ingestão.
- [ ] Marcar dados não confiáveis na resposta, distinguindo-os de conteúdo normativo revisado.
- [ ] Implementar limites de taxa, tamanho de resposta e exclusões configuráveis.
- [ ] Implementar auditoria de consultas (identidade, escopo, resultado, timestamp), sem registrar segredos.

## 2. Testes negativos
- [ ] Teste de acesso indevido (identidade sem escopo tenta recuperar fora do seu domínio).
- [ ] Teste de revogação (fonte revogada não retorna mesmo com escopo autorizado).
- [ ] Teste de injeção (conteúdo malicioso no corpus não é tratado como instrução).
- [ ] Teste de egress (resposta não extravasa limites de tamanho/escopo configurados).
- [ ] Registrar evidência ligada ao SHA antes de qualificar KE-M3.
