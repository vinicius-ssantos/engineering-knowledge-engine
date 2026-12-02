"""Valida rótulos antes da avaliação; não utiliza resultados de ranking."""
import hashlib,json
import benchmark_vetorial_dev as v

def main():
    base=v.b.DATA
    manifest=json.loads((base/"snapshots.json").read_text(encoding="utf-8"))
    cases=json.loads((base/"consultas-holdout.json").read_text(encoding="utf-8"))
    dev=json.loads((base/"consultas-dev.json").read_text(encoding="utf-8"))
    assert len(cases)==50 and len({c["id"] for c in cases})==50
    assert len({c["query"].casefold() for c in cases})==50
    assert not ({c["query"].casefold() for c in cases}&{c["query"].casefold() for c in dev})
    docs=v.load_docs(manifest)
    refs=[]
    for c in cases:
        data=docs[(c["repo"],c["path"])]
        lines=data.decode("utf-8-sig").splitlines()
        assert 1<=c["start"]<=c["end"]<=len(lines)
        span="\n".join(lines[c["start"]-1:c["end"]])
        assert span.strip()
        refs.append({"id":c["id"],"commit":manifest[c["repo"]],"span_sha256":hashlib.sha256(span.encode()).hexdigest()})
    out={"status":"candidato-holdout-autoria-agente-sem-revisao-independente","queries":len(cases),"query_sha256":hashlib.sha256((base/"consultas-holdout.json").read_bytes()).hexdigest(),"snapshots":manifest,"references":refs}
    print(json.dumps(out,indent=2))
if __name__=="__main__": main()
