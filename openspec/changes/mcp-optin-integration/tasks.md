## 1. Integração opt-in
- [ ] Mapear contratos existentes do Repo Research MCP e do Gateway relevantes para expor o motor de conhecimento como fonte adicional — **bloqueado**: depende da API de contexto qualificada (KE-M3).
- [ ] Implementar flag opt-in explícita por consumidor/agente (desabilitada por padrão).
- [ ] Garantir que o fetch GitHub existente permanece como caminho primário, sem substituição.
- [ ] Implementar fallback automático para os caminhos existentes quando o motor de conhecimento estiver indisponível ou não qualificado.
- [ ] Propagar autorização herdada da API de contexto sem ampliar escopo de acesso.

## 2. Testes
- [ ] Testes de contrato entre Gateway/Repo Research MCP e o motor de conhecimento.
- [ ] Testes ponta a ponta com a flag opt-in habilitada e desabilitada.
- [ ] Teste de rollback (desabilitar a integração sem impacto nos consumidores).
- [ ] Teste de indisponibilidade do motor de conhecimento (fallback sem erro visível ao usuário final).
- [ ] Registrar evidência ligada ao SHA antes de qualificar KE-M4. Sem produção até KE-M5 decidir GO.
