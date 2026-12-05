"""Invalidação incremental KE-M2: remove do índice fontes ausentes do commit atual."""
import argparse
import json
import pathlib
import subprocess

import psycopg


def caminhos_no_commit(repo, sha):
    saida = subprocess.check_output(["git", "-C", str(repo), "ls-tree", "-r", "--name-only", sha]).decode("utf-8", "replace")
    return {c for c in saida.splitlines() if c.endswith(".md")}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pilot-dir", required=True)
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--repositorio", required=True)
    parser.add_argument("--sha", required=True)
    args = parser.parse_args()
    atuais = caminhos_no_commit(pathlib.Path(args.pilot_dir) / args.repositorio, args.sha)
    with psycopg.connect(args.dsn, autocommit=True) as conn, conn.cursor() as cur:
        cur.execute("SELECT DISTINCT caminho FROM fonte_chunk WHERE repositorio = %s", (args.repositorio,))
        indexados = {linha[0] for linha in cur.fetchall()}
        removidos = sorted(indexados - atuais)
        for caminho in removidos:
            cur.execute("DELETE FROM fonte_chunk WHERE repositorio = %s AND caminho = %s", (args.repositorio, caminho))
    print(json.dumps({"repositorio": args.repositorio, "sha": args.sha, "removidos": removidos}, ensure_ascii=False))


if __name__ == "__main__":
    main()
