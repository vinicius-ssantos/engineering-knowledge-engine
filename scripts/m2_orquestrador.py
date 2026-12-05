"""Orquestrador KE-M2: coordena diff, invalidação e reindexação incremental."""
import argparse
import json
import pathlib
import subprocess
import sys

import psycopg


def executa_script(nome_script, root, args_dict):
    """Executa um script Python no mesmo ambiente."""
    script_path = root / "scripts" / nome_script
    cmd = [sys.executable, str(script_path)]
    for chave, valor in args_dict.items():
        if valor is not None:
            cmd.extend([f"--{chave}", str(valor)])
    resultado = subprocess.run(cmd, capture_output=True, text=True)
    if resultado.returncode != 0:
        raise RuntimeError(f"{nome_script} falhou: {resultado.stderr}")
    return json.loads(resultado.stdout)


def main():
    parser = argparse.ArgumentParser(
        description="Orquestrador KE-M2: processa mudança incremental de um repositório"
    )
    parser.add_argument("--pilot-dir", required=True, help="Diretório dos repositórios piloto")
    parser.add_argument("--dsn", required=True, help="String de conexão PostgreSQL")
    parser.add_argument("--repositorio", required=True, help="Nome do repositório (ex: central-mcp-gateway)")
    parser.add_argument("--sha-novo", required=True, help="SHA do novo commit a indexar")
    parser.add_argument("--ollama", default="http://127.0.0.1:11434", help="URL do Ollama")
    parser.add_argument("--inventario", help="Arquivo de inventário (padrão: benchmark/inventario-corpus.json)")
    args = parser.parse_args()

    root = pathlib.Path(__file__).resolve().parents[1]

    if not args.inventario:
        args.inventario = str(root / "benchmark" / "inventario-corpus.json")

    print(f"[M2] Orquestrando indexação de {args.repositorio} @ {args.sha_novo[:8]}")

    # 1. Análise de diff: identifica o que mudou
    print("[M2] Passo 1: Analisando diferenças via Git diff...")
    diff_resultado = executa_script("diff_indexador_m2.py", root, {
        "pilot_dir": args.pilot_dir,
        "dsn": args.dsn,
        "repositorio": args.repositorio,
        "sha_novo": args.sha_novo,
    })
    print(f"[M2] Encontrados: +{len(diff_resultado['adicionados'])} "
          f"~{len(diff_resultado['modificados'])} "
          f"-{len(diff_resultado['removidos'])} arquivos")

    # 2. Invalidação: remove chunks de arquivos deletados
    if diff_resultado["removidos"]:
        print("[M2] Passo 2: Invalidando arquivos removidos...")
        with psycopg.connect(args.dsn, autocommit=True) as conn:
            with conn.cursor() as cur:
                for arquivo in diff_resultado["removidos"]:
                    cur.execute(
                        "DELETE FROM fonte_chunk WHERE repositorio = %s AND caminho = %s",
                        (args.repositorio, arquivo)
                    )
        print(f"[M2] Removidos {len(diff_resultado['removidos'])} arquivos do índice")

    # 3. Reindexação: processa arquivos adicionados/modificados
    arquivos_afetados = diff_resultado["adicionados"] + diff_resultado["modificados"]
    if arquivos_afetados:
        print("[M2] Passo 3: Reindexando arquivos alterados...")
        ingestao_resultado = executa_script("ingerir_m1.py", root, {
            "pilot_dir": args.pilot_dir,
            "dsn": args.dsn,
            "ollama": args.ollama,
            "inventario": args.inventario,
        })
        print(f"[M2] Reindexados {ingestao_resultado.get('total_chunks', 0)} chunks")
    else:
        print("[M2] Nenhum arquivo para reindexar")

    # 4. Validação: verifica procedência
    print("[M2] Passo 4: Validando procedência...")
    with psycopg.connect(args.dsn) as conn:
        with conn.cursor() as cur:
            cur.execute(
                """SELECT COUNT(*) as invalidos FROM fonte_chunk
                   WHERE linha_inicio < 1 OR linha_fim < linha_inicio OR length(commit_sha) <> 40"""
            )
            invalidos = cur.fetchone()[0]
            if invalidos > 0:
                raise ValueError(f"Procedência inválida: {invalidos} chunks com metadados incorretos")

            cur.execute(
                "SELECT COUNT(*) FROM fonte_chunk WHERE repositorio = %s AND commit_sha = %s",
                (args.repositorio, args.sha_novo)
            )
            chunks_novo = cur.fetchone()[0]

    print(f"[M2] ✓ Procedência validada. Repositório tem {chunks_novo} chunks do novo commit")

    # Resultado final
    resultado = {
        "repositorio": args.repositorio,
        "sha_novo": args.sha_novo,
        "sha_anterior": diff_resultado.get("sha_antigo"),
        "adicionados": len(diff_resultado["adicionados"]),
        "modificados": len(diff_resultado["modificados"]),
        "removidos": len(diff_resultado["removidos"]),
        "chunks_indexados": chunks_novo,
        "status": "sucesso"
    }
    print(json.dumps(resultado, ensure_ascii=False))


if __name__ == "__main__":
    main()
