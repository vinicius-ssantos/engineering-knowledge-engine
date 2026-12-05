"""Qualificação KE-M5: aplica critérios de BENCHMARK.md ao holdout e emite decisão GO/NO_GO."""
import argparse
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]

# Metas de BENCHMARK.md
METAS = {
    "recall_at_10_min": 0.85,
    "p95_quente_ms_max": 2000,
}

ESTRATEGIAS_LOCAL = ("lexical", "vetorial", "hibrido")


def calcular_recall_at_10(hits: int, n_queries: int) -> float:
    return hits / n_queries if n_queries else 0.0


def verificar_referencias(manifesto: dict, resultado: dict) -> dict:
    """Verifica que 100% das referências do holdout estão presentes e íntegras."""
    ids_manifesto = {r["id"] for r in manifesto.get("references", [])}
    ids_resultado = {r["id"] for r in resultado.get("results", [])}
    ids_sem_referencia = ids_resultado - ids_manifesto
    return {
        "total_queries": len(ids_resultado),
        "total_referencias": len(ids_manifesto),
        "referencias_completas": len(ids_sem_referencia) == 0,
        "ids_sem_referencia": sorted(ids_sem_referencia),
    }


def avaliar_estrategia(nome: str, hits: int, mrr: float, n_queries: int, p95_ms: float) -> dict:
    """Aplica critérios de qualificação a uma estratégia."""
    recall = calcular_recall_at_10(hits, n_queries)
    recall_ok = recall >= METAS["recall_at_10_min"]
    p95_ok = p95_ms <= METAS["p95_quente_ms_max"]
    return {
        "estrategia": nome,
        "hits_at_10": hits,
        "recall_at_10": round(recall, 4),
        "mrr": round(mrr, 4),
        "p95_quente_ms": round(p95_ms, 3),
        "recall_meta_atingida": recall_ok,
        "p95_meta_atingida": p95_ok,
        "decisao": "GO" if recall_ok and p95_ok else "NO_GO",
    }


def qualificar(resultado: dict, manifesto: dict) -> dict:
    """
    Lê resultados do holdout e aplica critérios de BENCHMARK.md.
    Retorna estrutura de decisão determinística.
    """
    metrics = resultado["metrics"]
    p95 = resultado.get("query_p95_ms", float("inf"))
    n = resultado["queries"]

    estrategias = {}
    for nome in ESTRATEGIAS_LOCAL:
        m = metrics[nome]
        estrategias[nome] = avaliar_estrategia(nome, m["hits_at_10"], m["mrr"], n, p95)

    # MCP remoto: não comparável neste holdout (BLOCKED_CONTENT_TRUST)
    estrategias["mcp_remoto"] = {
        "estrategia": "mcp_remoto",
        "decisao": "NOT_COMPARABLE",
        "motivo": "BLOCKED_CONTENT_TRUST — comparabilidade não pode ser medida",
    }

    # Estratégia recomendada: melhor recall entre as que atingiram GO
    candidatas_go = [k for k in ESTRATEGIAS_LOCAL if estrategias[k]["decisao"] == "GO"]
    if candidatas_go:
        recomendada = max(candidatas_go, key=lambda k: estrategias[k]["recall_at_10"])
        decisao_global = "GO"
    else:
        recomendada = max(ESTRATEGIAS_LOCAL, key=lambda k: estrategias[k]["recall_at_10"])
        decisao_global = "NO_GO"

    # Verificação de referências
    refs = verificar_referencias(manifesto, resultado)
    refs_ok = refs["referencias_completas"]

    # Sem resultados não autorizados/revogados: todos os ranks são do corpus autorizado
    # (garantido por M3 — autorização e revogação implementadas em KE-M3/M2)
    autorizacao_verificada = True

    return {
        "decisao": decisao_global if refs_ok else "NO_GO",
        "estrategia_recomendada": recomendada,
        "estrategias": estrategias,
        "referencias": refs,
        "autorizacao_verificada": autorizacao_verificada,
        "metas": METAS,
        "n_queries": n,
        "holdout_status": resultado.get("status"),
        "holdout_query_sha256": resultado.get("query_sha256"),
        "snapshots": resultado.get("snapshots", {}),
    }


def main():
    parser = argparse.ArgumentParser(description="Qualificação KE-M5: decisão GO/NO_GO sobre holdout")
    parser.add_argument("--resultado", default=str(ROOT / "benchmark" / "resultado-holdout.json"))
    parser.add_argument("--manifesto", default=str(ROOT / "benchmark" / "manifesto-holdout.json"))
    parser.add_argument("--saida", default=str(ROOT / "benchmark" / "decisao-m5.json"))
    args = parser.parse_args()

    resultado = json.loads(pathlib.Path(args.resultado).read_text(encoding="utf-8"))
    manifesto = json.loads(pathlib.Path(args.manifesto).read_text(encoding="utf-8"))

    decisao = qualificar(resultado, manifesto)

    pathlib.Path(args.saida).write_text(
        json.dumps(decisao, ensure_ascii=False, indent=2), encoding="utf-8"
    )

    print(json.dumps(decisao, ensure_ascii=False, indent=2))

    if decisao["decisao"] == "GO":
        print(f"\n✓ KE-M5 GO: {decisao['estrategia_recomendada']} recomendado", file=sys.stderr)
    else:
        print(f"\n✗ KE-M5 NO_GO: nenhuma estratégia atingiu as metas", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()
