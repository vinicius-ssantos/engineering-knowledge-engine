"""Recuperação híbrida KE-M2: RRF (Reciprocal Rank Fusion) entre lexical e vetorial."""
import argparse
import json
import pathlib
import time
import urllib.request

try:
    import psycopg
except ImportError:
    psycopg = None  # type: ignore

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


def rrf_fusion(lexical_rankings, vetorial_rankings, k=60):
    """
    Combina dois rankings via RRF (Reciprocal Rank Fusion).

    RRF(d) = Σ(1 / (k + rank(d))) para cada ranking que contém d.

    Args:
        lexical_rankings: Lista de (arquivo, rank) em ordem
        vetorial_rankings: Lista de (arquivo, rank) em ordem
        k: Parâmetro de RRF (padrão 60, significa que 1º e 2º lugar têm diferença ~3%)

    Returns:
        Lista de arquivos ordenada por RRF score descendente
    """
    scores = {}

    # Contribuição do ranking lexical
    for rank, arquivo in enumerate(lexical_rankings, start=1):
        scores[arquivo] = scores.get(arquivo, 0) + 1.0 / (k + rank)

    # Contribuição do ranking vetorial
    for rank, arquivo in enumerate(vetorial_rankings, start=1):
        scores[arquivo] = scores.get(arquivo, 0) + 1.0 / (k + rank)

    # Ordena por score descendente
    return sorted(scores.items(), key=lambda x: x[1], reverse=True)


def recuperacao_lexical(conn, consulta, repo, limite=1000):
    """Busca full-text lexical no conteúdo dos chunks."""
    with conn.cursor() as cur:
        # Postgres full-text search com plainto_tsquery (ignora pontuação, case-insensitive)
        cur.execute(
            """SELECT DISTINCT caminho
               FROM fonte_chunk
               WHERE repositorio = %s AND modelo_digest = %s
                 AND to_tsvector('portuguese', conteudo) @@ plainto_tsquery('portuguese', %s)
               LIMIT %s""",
            (repo, DIGEST, consulta, limite)
        )
        return [r[0] for r in cur.fetchall()]


def recuperacao_vetorial(conn, consulta_vetor, repo, limite=1000):
    """Busca por similaridade vetorial (cosseno)."""
    with conn.cursor() as cur:
        cur.execute(
            """SELECT DISTINCT caminho
               FROM fonte_chunk
               WHERE repositorio = %s AND modelo_digest = %s
               ORDER BY embedding <=> %s::vector
               LIMIT %s""",
            (repo, DIGEST, consulta_vetor, limite)
        )
        return [r[0] for r in cur.fetchall()]


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--ollama", default="http://127.0.0.1:11434")
    parser.add_argument("--modo", choices=["lexical", "vetorial", "hibrida"], default="hibrida")
    parser.add_argument("--k-rrf", type=int, default=60, help="Parâmetro k para RRF")
    args = parser.parse_args()

    consultas = json.loads((ROOT / "benchmark" / "consultas-holdout.json").read_text(encoding="utf-8"))
    acertos, rr = 0, 0.0
    detalhes = []
    latencias = []

    with psycopg.connect(args.dsn) as conn:
        for c in consultas:
            inicio = time.perf_counter()

            # Recuperação lexical
            lexical_top = recuperacao_lexical(conn, c["query"], c["repo"], limite=1000)

            # Recuperação vetorial (precisa de embedding)
            v = vetor(embed(args.ollama, c["query"]))
            vetorial_top = recuperacao_vetorial(conn, v, c["repo"], limite=1000)

            latencias.append((time.perf_counter() - inicio) * 1000)

            # Seleciona ranking conforme modo
            if args.modo == "lexical":
                arquivos = lexical_top[:10]
            elif args.modo == "vetorial":
                arquivos = vetorial_top[:10]
            else:  # híbrida
                rrf_ranked = rrf_fusion(lexical_top, vetorial_top, k=args.k_rrf)
                arquivos = [arquivo for arquivo, _ in rrf_ranked[:10]]

            hit = c["path"] in arquivos
            if hit:
                acertos += 1
                rr += 1.0 / (arquivos.index(c["path"]) + 1)
            detalhes.append({"id": c["id"], "hit10": hit, "rank": arquivos.index(c["path"]) + 1 if hit else None})

    quentes = sorted(latencias[1:])
    p95 = quentes[min(len(quentes) - 1, int(0.95 * len(quentes)))]

    print(json.dumps({
        "modo": args.modo,
        "k_rrf": args.k_rrf if args.modo == "hibrida" else None,
        "consultas": len(consultas),
        "hit_at_10": acertos,
        "mrr": round(rr / len(consultas), 4),
        "latencia_fria_ms": round(latencias[0], 2),
        "latencia_quente_p95_ms": round(p95, 2),
        "detalhes": detalhes,
    }, ensure_ascii=False))


if __name__ == "__main__":
    main()
