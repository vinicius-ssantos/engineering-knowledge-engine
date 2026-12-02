"""Inventário de procedência; classificação declarativa, não autoridade."""
import collections
import hashlib
import json
import re
import benchmark_vetorial_dev as v

STATUS = re.compile(r"^\s*(?:-\s*)?status:\s*(.+)$",re.I)

def classify(path, text):
    if "/adr/" not in path:
        return "especificacao_snapshot" if path.startswith("openspec/specs/") else "contrato_nao_qualificado"
    lines=[line.replace("*","") for line in text.splitlines()[:20]]
    matches=[m.group(1).strip().casefold() for line in lines if (m:=STATUS.match(line))]
    if len(matches)!=1:
        return "desconhecido"
    value=matches[0]
    if value.startswith("superseded"):
        return "substituido"
    if value.startswith(("proposed","experimental")):
        return "proposta"
    if re.match(r"^accepted(?:\s|$)",value):
        return "aceito_declarado"
    return "desconhecido"

def inventory(manifest, docs):
    records=[]
    for (repo,path),data in sorted(docs.items()):
        text=data.decode("utf-8-sig")
        state=classify(path,text)
        records.append({"repository":repo,"commit":manifest[repo],"path":path,
                        "sha256":hashlib.sha256(data).hexdigest(),"lines":len(text.splitlines()),
                        "bytes":len(data),"status":state,
                        "normative_authority":False})
    return records

def main():
    manifest=json.loads((v.b.DATA/"snapshots.json").read_text(encoding="utf-8"))
    docs=v.load_docs(manifest)
    scan=v.scan(docs)
    records=inventory(manifest,docs)
    print(json.dumps({"scope":"snapshot-offline-sem-autoridade-normativa",
                      "snapshots":manifest,"scan":scan,
                      "counts":dict(collections.Counter(x["status"] for x in records)),
                      "documents":records},indent=2,ensure_ascii=True))

if __name__=="__main__":main()
