"""Valor incremental do KE vetorial sobre busca lexical pura (Recall@10, holdout 50 queries)."""
import argparse
import hashlib
import json
import pathlib

ROOT = pathlib.Path(__file__).resolve().parents[1]
BENCH = ROOT / "benchmark"
LIMITE = 10


def classificar_query(resultado: dict) -> dict:
    l = resultado.get("lexical")
    v = resultado.get("vetorial")
    return {
        "id": resultado["id"],
        "lexical_hit": l is not None and l <= LIMITE,
        "vetorial_hit": v is not None and v <= LIMITE,
    }


def avaliar(holdout: dict) -> dict:
    """Calcula valor incremental a partir dos ranks por query já registrados no holdout."""
    resultados = holdout.get("results", [])
    cls = [classificar_query(r) for r in resultados]

    ambos       = [c for c in cls if     c["lexical_hit"] and     c["vetorial_hit"]]
    vet_only    = [c for c in cls if not c["lexical_hit"] and     c["vetorial_hit"]]
    lex_only    = [c for c in cls if     c["lexical_hit"] and not c["vetorial_hit"]]
    nenhum      = [c for c in cls if not c["lexical_hit"] and not c["vetorial_hit"]]

    n_lex = len(ambos) + len(lex_only)
    n_vet = len(ambos) + len(vet_only)
    misses_lex = len(vet_only) + len(nenhum)

    return {
        "n_queries": len(resultados),
        "limite_recall": LIMITE,
        "lexical_hits_at_10": n_lex,
        "vetorial_hits_at_10": n_vet,
        "hits_ambos": len(ambos),
        "hits_vetorial_only": len(vet_only),
        "hits_lexical_only": len(lex_only),
        "hits_nenhum": len(nenhum),
        "valor_incremental_absoluto": len(vet_only),
        "valor_incremental_pct_sobre_lexical": round(len(vet_only) / n_lex * 100, 1) if n_lex > 0 else 0.0,
        "recuperacao_de_misses_lexical_pct": round(len(vet_only) / misses_lex * 100, 1) if misses_lex > 0 else 100.0,
        "ids_vetorial_only": [c["id"] for c in vet_only],
        "ids_lexical_only": [c["id"] for c in lex_only],
        "ids_nenhum": [c["id"] for c in nenhum],
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--holdout", default=str(BENCH / "resultado-holdout.json"))
    parser.add_argument("--saida", default=str(BENCH / "valor-incremental.json"))
    args = parser.parse_args()

    holdout_path = pathlib.Path(args.holdout)
    holdout = json.loads(holdout_path.read_text(encoding="utf-8"))
    r = avaliar(holdout)

    saida = {
        "data": "2026-12-05",
        "origem": "avaliar_valor_incremental.py",
        "corpus_digest": holdout.get("digest"),
        "holdout_sha256": hashlib.sha256(holdout_path.read_bytes()).hexdigest(),
        "resultado": r,
        "interpretacao": (
            f"Das {r['n_queries']} queries do holdout, o KE vetorial encontra "
            f"{r['hits_vetorial_only']} queries que a busca lexical pura perderia "
            f"({r['valor_incremental_pct_sobre_lexical']}% a mais que lexical). "
            f"Das {r['hits_vetorial_only'] + r['hits_nenhum']} queries que lexical perde, "
            f"KE recupera {r['recuperacao_de_misses_lexical_pct']}%."
        ),
    }

    pathlib.Path(args.saida).write_text(
        json.dumps(saida, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    print(json.dumps(saida, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
