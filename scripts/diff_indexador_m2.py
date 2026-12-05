"""Indexação incremental KE-M2: processa apenas mudanças via Git diff."""
import argparse
import json
import pathlib
import subprocess

import psycopg


def git(repo, *args):
    return subprocess.check_output(["git", "-C", str(repo), *args]).decode("utf-8", "replace")


def sha_ultimo_commit_indexado(conn, repositorio):
    """Obtém o SHA do último commit indexado para um repositório."""
    with conn.cursor() as cur:
        cur.execute(
            "SELECT DISTINCT commit_sha FROM fonte_chunk WHERE repositorio = %s ORDER BY criado_em DESC LIMIT 1",
            (repositorio,)
        )
        resultado = cur.fetchone()
        return resultado[0] if resultado else None


def arquivos_em_commit(repo_path, sha):
    """Lista todos os arquivos .md em um commit."""
    saida = git(repo_path, "ls-tree", "-r", "--name-only", sha)
    return {c for c in saida.splitlines() if c.endswith(".md")}


def diff_tree(repo_path, sha_antigo, sha_novo):
    """
    Retorna dict com listas de arquivos por operação.
    Resultado: {"adicionados": [...], "modificados": [...], "removidos": [...], "renomeados": {...}}
    """
    if not sha_antigo:
        # Primeira indexação: todos os arquivos são "adicionados"
        return {
            "adicionados": sorted(arquivos_em_commit(repo_path, sha_novo)),
            "modificados": [],
            "removidos": [],
            "renomeados": {}
        }

    # Pega diff-tree entre commits
    saida = git(repo_path, "diff-tree", "--no-commit-id", "-r", "-M", sha_antigo, sha_novo)
    adicionados, modificados, removidos, renomeados = [], [], [], {}

    for linha in saida.splitlines():
        if not linha.strip():
            continue
        partes = linha.split()
        # Formato: :old_mode new_mode old_hash new_hash status[score] path [new_path]
        if len(partes) < 5:
            continue

        status = partes[4] if len(partes) > 4 else ""
        path = partes[5] if len(partes) > 5 else ""

        if not path.endswith(".md"):
            continue

        if status.startswith("A"):  # Added
            adicionados.append(path)
        elif status.startswith("M"):  # Modified
            modificados.append(path)
        elif status.startswith("D"):  # Deleted
            removidos.append(path)
        elif status.startswith("R"):  # Renamed
            new_path = partes[6] if len(partes) > 6 else path
            renomeados[path] = new_path

    return {
        "adicionados": adicionados,
        "modificados": modificados,
        "removidos": removidos,
        "renomeados": renomeados
    }


def arquivos_afetados(diff):
    """Lista todos os arquivos que precisam de reprocessamento (adicionados + modificados)."""
    return diff["adicionados"] + diff["modificados"]


def relatorio_diff(repositorio, sha_novo, diff):
    """Cria relatório estruturado da diferença."""
    return {
        "repositorio": repositorio,
        "sha": sha_novo,
        "adicionados": diff["adicionados"],
        "modificados": diff["modificados"],
        "removidos": diff["removidos"],
        "renomeados": diff["renomeados"],
        "total_afetados": len(arquivos_afetados(diff)),
        "total_removidos": len(diff["removidos"])
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pilot-dir", required=True)
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--repositorio", required=True)
    parser.add_argument("--sha-novo", required=True)
    args = parser.parse_args()

    pilot = pathlib.Path(args.pilot_dir)
    repo_path = pilot / args.repositorio

    with psycopg.connect(args.dsn, autocommit=True) as conn:
        sha_antigo = sha_ultimo_commit_indexado(conn, args.repositorio)
        diff = diff_tree(repo_path, sha_antigo, args.sha_novo)

        # Identifica arquivos a remover (deletados no novo commit)
        if diff["removidos"]:
            with conn.cursor() as cur:
                for arquivo in diff["removidos"]:
                    cur.execute(
                        "DELETE FROM fonte_chunk WHERE repositorio = %s AND caminho = %s",
                        (args.repositorio, arquivo)
                    )

        # Identifica arquivos a reprocessar (adicionados ou modificados)
        afetados = arquivos_afetados(diff)

    relatorio = relatorio_diff(args.repositorio, args.sha_novo, diff)
    relatorio["sha_antigo"] = sha_antigo
    relatorio["arquivos_para_reindexar"] = afetados
    print(json.dumps(relatorio, ensure_ascii=False))


if __name__ == "__main__":
    main()
