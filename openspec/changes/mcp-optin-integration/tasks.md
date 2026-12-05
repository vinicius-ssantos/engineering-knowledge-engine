## 1. Integração opt-in
- [x] Mapear contratos: `scripts/integrar_m4_optin.py` — `integrar()` aceita resultados GitHub + conexão KE + `ContextoRequest`, retorna `List[ResultadoFonte]` unificada.
- [x] Implementar flag opt-in explícita por consumidor/agente: `DEFAULT_OPTIN = False`; KE nunca ativado automaticamente.
- [x] Garantir que o fetch GitHub permanece como caminho primário: GitHub sempre aparece antes do KE na lista de resultados, independente da configuração.
- [x] Implementar fallback automático: `conn=None` ou exceção de conexão → retorna só resultados GitHub sem erro visível.
- [x] Propagar autorização herdada da API de contexto sem ampliar escopo: `ContextoRequest` propagada intacta para `recuperar_m3_api`.

## 2. Testes
- [x] Testes de contrato entre Gateway e motor de conhecimento: `tests/test_m4_optin.py` — opt-in desabilitado retorna apenas GitHub; opt-in habilitado adiciona KE.
- [x] Testes ponta a ponta com flag opt-in habilitada e desabilitada: 7 testes unitários verificam comportamento em ambos os modos.
- [x] Teste de rollback: desabilitar opt-in em runtime restaura comportamento original sem erro.
- [x] Teste de indisponibilidade: `conn=None` → KE invisível ao consumidor, GitHub retornado normalmente.
- [x] Registrar evidência ligada ao SHA antes de qualificar KE-M4: commit `e51437e` com 12/12 testes (7 unitários + 5 integração).
