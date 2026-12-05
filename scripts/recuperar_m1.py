"""Recuperação do protótipo KE-M1 a partir do pgvector, avaliada no holdout de 50 consultas."""
import argparse
import json
import pathlib
import time
import urllib.request

import psycopg

ROOT = pathlib.Path(__file__).resolve().parents[1]
MODEL = "qwen3-embedding:0.6b"
DIGEST = "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d"


def embed(ollama, texto):
    corpo = json.dumps({"model": MODEL, "input": [texto], "truncate": False}).encode("utf-8")
    req = urllib.request.Request(f"{ollama}/api/embed", data=corpo, headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)["embeddings"][0]


def vetor(valores):
    return "[" + ",".join(repr(float(v)) for v in valores) + "]"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--ollama", default="http://127.0.0.1:11434")
    args = parser.parse_args()
    consultas = json.loads((ROOT / "benchmark" / "consultas-holdout.json").read_text(encoding="utf-8"))
    acertos, rr = 0, 0.0
    detalhes = []
    latencias = []
    with psycopg.connect(args.dsn) as conn:
        for c in consultas:
            inicio = time.perf_counter()
            v = vetor(embed(args.ollama, c["query"]))
            with conn.cursor() as cur:
                cur.execute(
                    """SELECT repositorio, caminho, linha_inicio, linha_fim
                       FROM fonte_chunk WHERE repositorio = %s AND modelo_digest = %s
                       ORDER BY embedding <=> %s::vector LIMIT 1000""",
                    (c["repo"], DIGEST, v),
                )
                linhas = cur.fetchall()
            latencias.append((time.perf_counter() - inicio) * 1000)
            arquivos = []
            for _, caminho, _, _ in linhas:
                if caminho not in arquivos:
                    arquivos.append(caminho)
                if len(arquivos) == 10:
                    break
            hit = c["path"] in arquivos
            if hit:
                acertos += 1
                rr += 1.0 / (arquivos.index(c["path"]) + 1)
            detalhes.append({"id": c["id"], "hit10": hit, "rank": arquivos.index(c["path"]) + 1 if hit else None})
    quentes = sorted(latencias[1:])
    p95 = quentes[min(len(quentes) - 1, int(0.95 * len(quentes)))]
    print(json.dumps({
        "consultas": len(consultas),
        "hit_at_10": acertos,
        "mrr": round(rr / len(consultas), 4),
        "latencia_fria_ms": round(latencias[0], 2),
        "latencia_quente_p95_ms": round(p95, 2),
        "escopo": "busca restrita ao repositório de cada consulta, arquivo máximo por consulta",
        "detalhes": detalhes,
    }, ensure_ascii=False))


if __name__ == "__main__":
    main()
