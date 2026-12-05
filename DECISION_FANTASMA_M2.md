# Decisão: Limpeza da linha de teste `docs/fantasma-m2.md`

**Data:** 2026-12-05  
**Decisão:** REMOVER (Opção A)  
**Status:** Documentada para execução  

## Contexto
- Uma tentativa anterior inseriu linha de teste na tabela `fonte_chunk`
- Caminho: `docs/fantasma-m2.md`
- Repositório: `central-mcp-gateway`
- Situação: Só existe no banco, não no repositório (inconsistência)
- Execução anterior foi interrompida, possivelmente parcial

## Razão da decisão
1. **Inconsistência**: Linha existe no banco mas não corresponde a repositório real
2. **Reprodutibilidade**: Base de testes deve ser limpa para M2 integration
3. **Conformidade**: AGENTS.md exige rastreabilidade verificável (não há SHA verificável para esta linha)
4. **Próximas etapas**: Testes de M2 precisam de estado inicial limpo

## Comando a executar (quando psql/banco estiver disponível)

```sql
DELETE FROM fonte_chunk WHERE caminho='docs/fantasma-m2.md';
SELECT COUNT(*) FROM fonte_chunk;
```

Conexão: `postgresql://postgres:ke_local_only@127.0.0.1:55432/ke`

## Próximo estado
Após execução:
- ✅ Pendência imediata RESOLVIDA
- ✅ Pode prosseguir com testes de invalidação de M2
- ✅ Pode prosseguir com integração de M2 (RRF híbrido, diff de Git)
