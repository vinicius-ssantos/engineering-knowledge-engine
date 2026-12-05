# Teste e validação de KE-M2

## Estado atual (commit 07255c0)

KE-M2 (hybrid-versioned-retrieval) implementado com:
- ✅ Testes de invalidação (tests/test_m2_invalidacao.py)
- ✅ RRF híbrida: lexical + vetorial (scripts/recuperar_m2_hibrida.py)
- ✅ Diff-based indexing (scripts/diff_indexador_m2.py)
- ✅ Testes de recuperação (tests/test_m2_recuperacao_hibrida.py)
- ✅ Orquestrador end-to-end (scripts/m2_orquestrador.py)

## Pré-requisitos

```bash
# Variável de ambiente para testes
export KE_M1_DSN="postgresql://postgres:ke_local_only@127.0.0.1:55432/ke"

# Container PostgreSQL deve estar rodando
docker ps | grep ke-m1-pgvector

# Ollama 0.30.10 com modelo qwen3-embedding:0.6b
ollama ps | grep qwen3-embedding
```

## Executar testes de invalidação

```bash
cd C:\Users\vinicius\Documents\workspace\engineering-knowledge-engine
python -m pytest tests/test_m2_invalidacao.py -v

# Testes cobrem:
# - Procedência de commit_sha (40 hex chars)
# - Procedência de intervalo de linhas (linha_inicio >= 1, linha_fim >= linha_inicio)
# - Detecção de fonte removida
# - UPSERT não duplica
# - Intervalo permite reconstruir conteúdo original
```

## Executar testes de recuperação híbrida

```bash
python -m pytest tests/test_m2_recuperacao_hibrida.py -v

# Testes cobrem:
# - RRF fusion combina dois rankings
# - RRF é simétrica
# - Parâmetro k controla peso relativo
# - Busca lexical case-insensitive
# - Busca lexical ignora pontuação
```

## Testar recuperação híbrida

```bash
# Modo lexical (texto completo)
python scripts/recuperar_m2_hibrida.py \
  --dsn "postgresql://postgres:ke_local_only@127.0.0.1:55432/ke" \
  --modo lexical

# Modo vetorial (similaridade cosseno)
python scripts/recuperar_m2_hibrida.py \
  --dsn "postgresql://postgres:ke_local_only@127.0.0.1:55432/ke" \
  --modo vetorial

# Modo híbrida (RRF com k=60 padrão)
python scripts/recuperar_m2_hibrida.py \
  --dsn "postgresql://postgres:ke_local_only@127.0.0.1:55432/ke" \
  --modo hibrida \
  --k-rrf 60

# Resultado: JSON com Hit@10, MRR, latência p95
```

## Testar diff e indexação incremental

```bash
# Analisar mudanças entre commits
python scripts/diff_indexador_m2.py \
  --pilot-dir C:\Users\vinicius\.local\pilot \
  --dsn "postgresql://postgres:ke_local_only@127.0.0.1:55432/ke" \
  --repositorio central-mcp-gateway \
  --sha-novo <novo-commit-sha>

# Resultado: JSON com adicionados, modificados, removidos
```

## Testar orquestrador end-to-end

```bash
# Coordena: diff → invalidação → reindexação → validação
python scripts/m2_orquestrador.py \
  --pilot-dir C:\Users\vinicius\.local\pilot \
  --dsn "postgresql://postgres:ke_local_only@127.0.0.1:55432/ke" \
  --repositorio central-mcp-gateway \
  --sha-novo <novo-commit-sha>

# Resultado: JSON com status e contagem final
```

## Comparação de Modos

Executar com holdout de 50 consultas para comparar:

```bash
# Lexical (baseline)
python scripts/recuperar_m2_hibrida.py --modo lexical --dsn ... > resultado-lexical.json

# Vetorial (baseline)
python scripts/recuperar_m2_hibrida.py --modo vetorial --dsn ... > resultado-vetorial.json

# Híbrida (RRF)
python scripts/recuperar_m2_hibrida.py --modo hibrida --dsn ... --k-rrf 60 > resultado-hibrida.json

# Comparar Hit@10 e MRR
```

## Próximos passos

1. Executar testes para validar funcionalidade
2. Comparar Hit@10 e MRR entre modos (lexical vs vetorial vs híbrida)
3. Registrar evidência de desempenho
4. Avançar para M3 (API com autorização e testes negativos)

## Decisão esperada após validação

```
KE-M2: GO quando:
- Todos os testes passam (5/5 test_m2_invalidacao.py, 5/5 test_m2_recuperacao_hibrida.py)
- Hit@10 híbrida >= Hit@10 lexical e Hit@10 vetorial (melhoria via fusão RRF)
- Latência p95 < 300ms (similar a M1)
- Orquestrador end-to-end executa sem erro
- Procedência verificável (100% chunks têm commit_sha, linha_inicio, linha_fim válidos)
```
