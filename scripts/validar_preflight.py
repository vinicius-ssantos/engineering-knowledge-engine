"""Verificação de integridade do inventário, sem ler fontes privadas."""
import collections
import json
import re
from pathlib import Path
base=Path(__file__).resolve().parents[1]/"benchmark"
def read(p):return json.loads((base/p).read_text(encoding="utf-8"))
def main():
    manifest=read("snapshots.json")
    inventory=read("inventario-corpus.json")
    resources=read("recursos-m0-interrupcao.json")
    assert inventory["snapshots"]==manifest
    docs=inventory["documents"]
    assert len(docs)==75==len({(x["repository"],x["path"]) for x in docs})
    assert inventory["counts"]==dict(collections.Counter(x["status"] for x in docs))
    assert inventory["scan"]["exit_code"]==0
    for x in docs:
        assert x["commit"]==manifest[x["repository"]]
        assert re.fullmatch(r"[0-9a-f]{64}",x["sha256"])
        assert x["lines"]>0 and x["bytes"]>0 and x["normative_authority"] is False
        assert x["status"] in {"aceito_declarado","proposta","substituido","desconhecido","especificacao_snapshot","contrato_nao_qualificado"}
    assert resources["scope"]=="host-shared-observational-aborted"
    assert resources["status"]=="ABORTED_RESOURCE_GUARD"
    assert resources["exit_code"]!=0 and resources["qualification"]=="NOT_PROVEN"
    print("Integridade de procedência e amostras aprovada; não é qualificação operacional.")
if __name__=="__main__":main()
