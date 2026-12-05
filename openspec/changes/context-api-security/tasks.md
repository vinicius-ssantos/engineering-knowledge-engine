## 1. API e autorização
- [x] Definir contrato da API de contexto: `scripts/recuperar_m3_api.py` — `ContextoRequest` (identidade, escopo, repositorios), `ContextoChunk` (caminho, conteudo, confiabilidade, auditoria).
- [x] Implementar autorização por identidade/escopo com fail-closed: identidade vazia ou escopo vazio → `autorizado=False`, zero chunks retornados.
- [x] Integrar exclusão de segredos ao pipeline de resposta: `excluir_segredos()` remove RSA keys, `ghp_` tokens, `api_key=` antes de retornar chunks.
- [x] Marcar dados não confiáveis na resposta: `ContextoChunk.confiabilidade = "normativo" | "nao_confiavel"` por repositório.
- [x] Implementar limites de tamanho de resposta: `MAX_BYTES_RESPOSTA = 50 * 1024`; `aplicar_limite_egress()` trunca chunks excedentes.
- [x] Implementar auditoria de consultas: `auditar()` registra SHA-256 da consulta, escopo, resultado — nunca o texto em si.

## 2. Testes negativos
- [x] Teste de acesso indevido: identidade sem escopo retorna `autorizado=False` sem chunks.
- [x] Teste de revogação: fonte deletada do índice M2 não retorna mesmo com escopo autorizado.
- [x] Teste de injeção: conteúdo com instrução maliciosa marcado como `nao_confiavel`.
- [x] Teste de egress: resposta truncada quando total de bytes excede 50KB.
- [x] Registrar evidência ligada ao SHA antes de qualificar KE-M3: commit `f657cea` com 22/22 testes (18 unitários + 4 integração).
