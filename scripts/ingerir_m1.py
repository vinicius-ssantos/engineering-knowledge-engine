"""Ingestão reproduzível do protótipo KE-M1: snapshots pinados -> chunks -> embedding Ollama -> pgvector."""
import argparse
import json
import pathlib
import subprocess
import urllib.request

import psycopg

MAX_CHARS = 1400
BATCH = 4
MODEL = "qwen3-embedding:0.6b"
DIGEST = "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d"
ROOT = pathlib.Path(__file__).resolve().parents[1]


def git(repo, *args):
    return subprocess.check_output(["git", "-C", str(repo), *args]).decode("utf-8", "replace")


def documentos(repo, sha):
    for caminho in git(repo, "ls-tree", "-r", "--name-only", sha).splitlines():
        if caminho.endswith(".md"):
            yield caminho, git(repo, "show", f"{sha}:{caminho}")


def chunks(texto):
    atual, inicio, fim = [], 1, 0
    for numero, linha in enumerate(texto.splitlines(), start=1):
        if atual and sum(len(x) + 1 for x in atual) + len(linha) > MAX_CHARS:
            yield inicio, fim, "\n".join(atual)
            atual, inicio = [], numero
        if not atual:
            inicio = numero
        atual.append(linha)
        fim = numero
    if atual:
        yield inicio, fim, "\n".join(atual)


def embed(ollama, textos):
    corpo = json.dumps({"model": MODEL, "input": textos, "truncate": False}).encode("utf-8")
    req = urllib.request.Request(f"{ollama}/api/embed", data=corpo, headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)["embeddings"]


def vetor(valores):
    return "[" + ",".join(repr(float(v)) for v in valores) + "]"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--pilot-dir", required=True)
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--ollama", default="http://127.0.0.1:11434")
    parser.add_argument("--inventario", default=str(ROOT / "benchmark" / "inventario-corpus.json"))
    args = parser.parse_args()
    snapshots = json.loads((ROOT / "benchmark" / "snapshots.json").read_text(encoding="utf-8"))
    inventario = json.loads(pathlib.Path(args.inventario).read_text(encoding="utf-8"))["documents"]
    permitidos = {(d["repository"], d["path"]) for d in inventario}
    pilot = pathlib.Path(args.pilot_dir)
    total = 0
    with psycopg.connect(args.dsn, autocommit=True) as conn:
        with conn.cursor() as cur:
            cur.execute("TRUNCATE fonte_chunk RESTART IDENTITY")
        for repo, sha in snapshots.items():
            itens = []
            for caminho, texto in documentos(pilot / repo, sha):
                if (repo, caminho) not in permitidos:
                    continue
                for inicio, fim, conteudo in chunks(texto):
                    itens.append((caminho, inicio, fim, conteudo))
            for i in range(0, len(itens), BATCH):
                lote = itens[i:i + BATCH]
                vetores = embed(args.ollama, [c for *_, c in lote])
                with conn.cursor() as cur:
                    for (caminho, inicio, fim, conteudo), v in zip(lote, vetores):
                        cur.execute(
                            """INSERT INTO fonte_chunk
                               (repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo, embedding, modelo_digest)
                               VALUES (%s, %s, %s, %s, %s, %s, %s::vector, %s)
                               ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio, linha_fim)
                               DO UPDATE SET conteudo = EXCLUDED.conteudo, embedding = EXCLUDED.embedding,
                                             modelo_digest = EXCLUDED.modelo_digest""",
                            (repo, sha, caminho, inicio, fim, conteudo, vetor(v), DIGEST),
                        )
                total += len(lote)
            print(json.dumps({"repo": repo, "sha": sha, "chunks": len(itens)}))
    print(json.dumps({"total_chunks": total, "modelo_digest": DIGEST}))


if __name__ == "__main__":
    main()
