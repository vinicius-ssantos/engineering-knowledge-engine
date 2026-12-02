"""Verifica integridade estrutural dos resultados, sem acesso ao corpus privado."""
import hashlib
import json
import statistics
from pathlib import Path
base=Path(__file__).resolve().parents[1]/"benchmark"
def read(name):
    return json.loads((base/name).read_text(encoding="utf-8"))
def main():
    cases=read("consultas-holdout.json")
    frozen=read("manifesto-holdout.json")
    report=read("resultado-holdout.json")
    dev=read("consultas-dev.json")
    manifest=read("snapshots.json")
    ids={c["id"] for c in cases}
    assert len(cases)==len(ids)==50
    assert not ({c["query"].casefold() for c in cases}&{c["query"].casefold() for c in dev})
    assert frozen["query_sha256"]==report["query_sha256"]==hashlib.sha256((base/"consultas-holdout.json").read_bytes()).hexdigest()
    assert frozen["snapshots"]==report["snapshots"]==manifest
    assert {r["id"] for r in frozen["references"]}==ids
    assert len(report["results"])==50 and {r["id"] for r in report["results"]}==ids
    for ref in frozen["references"]:
        case=next(c for c in cases if c["id"]==ref["id"])
        assert ref["commit"]==manifest[case["repo"]]
        assert len(ref["span_sha256"])==64 and 1<=case["start"]<=case["end"]
    for key in ("lexical","vetorial","hibrido"):
        ranks=[r[key] for r in report["results"]]
        assert all(x is None or 1<=x<=report["documents"] for x in ranks)
        assert report["metrics"][key]["hits_at_10"]==sum(x is not None and x<=10 for x in ranks)
        assert report["metrics"][key]["mrr"]==round(statistics.mean(1/x if x else 0 for x in ranks),4)
    assert report["status"]=="candidato-holdout-sem-revisao-independente"
    print("Integridade estrutural do candidato a holdout aprovada; revisão semântica independente pendente.")
if __name__=="__main__":main()
