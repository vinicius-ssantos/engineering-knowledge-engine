"""Experimento local de recuperação; não é serviço nem holdout independente."""
import argparse
import collections
import ctypes
import hashlib
import json
import math
import os
import pathlib
import re
import statistics
import subprocess
import tempfile
import time
import urllib.request
import baseline_lexical as b

MODEL = "qwen3-embedding:0.6b"
DIGEST = "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d"
BASE = "http://127.0.0.1:11434"
MAX_CHARS = 1400
MAX_DOCS = 100
MAX_BYTES = 2 * 1024 * 1024

def load_docs(manifest):
    docs = {}
    for name, sha in manifest.items():
        if not re.fullmatch(r"[a-z0-9-]+", name) or not re.fullmatch(r"[0-9a-f]{40}", sha):
            raise ValueError("Manifesto inválido")
        repo = b.PILOT / name
        if b.git(repo, "rev-parse", "HEAD").decode().strip() != sha:
            raise RuntimeError("Snapshot divergente")
        for raw in b.git(repo, "ls-tree", "-r", "-z", sha).split(b"\0"):
            if not raw:
                continue
            header, path = raw.decode("utf-8").split("\t", 1)
            mode, kind, blob = header.split()
            if mode != "100644" or kind != "blob" or not b.PATTERN.fullmatch(path):
                continue
            data = b.git(repo, "cat-file", "blob", blob)
            if len(data) > 256 * 1024:
                raise RuntimeError("Documento excede limite")
            docs[(name, path)] = data
    if not docs or len(docs) > MAX_DOCS or sum(map(len, docs.values())) > MAX_BYTES:
        raise RuntimeError("Corpus fora dos limites")
    return docs

def scan(docs):
    # Materialização efêmera de blobs regulares, nunca checkout arbitrário.
    with tempfile.TemporaryDirectory(prefix="ke-corpus-", dir=b.ROOT / ".local") as tmp:
        root = pathlib.Path(tmp)
        for (repo, path), data in docs.items():
            dest = root / repo / path
            if not dest.resolve().is_relative_to(root.resolve()):
                raise RuntimeError("Caminho inválido")
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_bytes(data)
        env = {k:v for k,v in os.environ.items() if k not in ("GITLEAKS_CONFIG","GITLEAKS_CONFIG_TOML")}
        result = subprocess.run(["gitleaks","dir",str(root),"--redact=100","--no-banner",
                                 "--no-color","--ignore-gitleaks-allow","--exit-code","10",
                                 "--log-level","error","--gitleaks-ignore-path",str(root / "empty-ignore"),
                                 "--timeout","60"], cwd=root, env=env, capture_output=True, timeout=75)
        if result.returncode != 0:
            raise RuntimeError("Scan recusado: código " + str(result.returncode))
    return {"engine":"gitleaks","exit_code":0,"documents":len(docs),"scope":"blobs selecionados; sem garantia absoluta de ausência de segredos"}

def chunks(text):
    # Limite conservador de caracteres; a API recusa excesso de tokens.
    parts = []
    while text:
        if len(text) <= MAX_CHARS:
            parts.append(text)
            break
        end = text.rfind("\n", MAX_CHARS//2, MAX_CHARS)
        if end < 0:
            end = MAX_CHARS
        else:
            end += 1
        parts.append(text[:end])
        text = text[end:]
    return [p for p in parts if p.strip()]

def api(path, payload=None):
    data = None if payload is None else json.dumps(payload).encode("utf-8")
    request = urllib.request.Request(BASE + path, data=data, headers={"Content-Type":"application/json"})
    with urllib.request.urlopen(request, timeout=45) as response:
        return json.load(response)

def guard():
    class Memory(ctypes.Structure):
        _fields_ = [("length",ctypes.c_ulong),("load",ctypes.c_ulong)] + [(k,ctypes.c_ulonglong) for k in
            ("total","available","total_page","avail_page","total_virtual","avail_virtual","avail_extended")]
    m=Memory(); m.length=ctypes.sizeof(m)
    if os.name == "nt":
        if not ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(m)) or m.available < 4*1024**3:
            raise RuntimeError("RAM livre abaixo de 4 GiB; experimento interrompido")
    running=api("/api/ps")["models"]
    if any(x["name"] != MODEL for x in running):
        raise RuntimeError("Outro modelo em uso; experimento interrompido")
    if any(x.get("context_length") != 2048 for x in running):
        raise RuntimeError("Contexto inesperado; não interferir em execução compartilhada")

def embed(texts):
    if not texts or len(texts)>4 or any(len(t)>MAX_CHARS for t in texts):
        raise ValueError("Lote inválido")
    guard()
    response=api("/api/embed", {"model":MODEL,"input":texts,"truncate":False,
                "keep_alive":"30s","options":{"num_ctx":2048}})
    vectors=response["embeddings"]
    if len(vectors)!=len(texts):
        raise RuntimeError("Quantidade de vetores inválida")
    for v in vectors:
        if len(v)!=1024 or not all(map(math.isfinite,v)):
            raise RuntimeError("Vetor inválido")
        norm=math.sqrt(sum(x*x for x in v))
        if not .99 <= norm <= 1.01:
            raise RuntimeError("Norma inesperada")
    return vectors

def rrf(lex, vec):
    score=collections.defaultdict(float)
    for ranks in (lex, vec):
        for i,key in enumerate(ranks,1):
            score[key]+=1/(60+i)
    return sorted(score,key=lambda key:(-score[key],key))

def metrics(rows, key):
    ranks=[r[key] for r in rows]
    return {"hits_at_10":sum(x is not None and x<=10 for x in ranks),
            "mrr":round(statistics.mean(1/x if x else 0 for x in ranks),4)}

def position(ranked,target):
    return ranked.index(target)+1 if target in ranked else None

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--dataset",choices=["dev","holdout"],default="dev")
    args=parser.parse_args()
    dataset=b.DATA/("consultas-"+args.dataset+".json")
    if args.dataset=="holdout":
        frozen=json.loads((b.DATA/"manifesto-holdout.json").read_text(encoding="utf-8"))
        if hashlib.sha256(dataset.read_bytes()).hexdigest()!=frozen["query_sha256"]:
            raise RuntimeError("Hash do conjunto divergente")
    started=time.perf_counter()
    manifest=json.loads((b.DATA/"snapshots.json").read_text(encoding="utf-8"))
    cases=json.loads(dataset.read_text(encoding="utf-8"))
    if len(cases)!=50 or len({c["id"] for c in cases})!=50:
        raise RuntimeError("Conjunto inesperado")
    docs=load_docs(manifest)
    security=scan(docs)
    print("Scan aprovado: "+str(len(docs))+" documentos",file=__import__("sys").stderr,flush=True)
    # Classificação documental, nunca decisão normativa.
    categories=collections.Counter("adr" if p.startswith("docs/adr/") else
        "especificacao" if p.startswith("openspec/specs/") else "contrato" for _,p in docs)
    tags=[m for m in api("/api/tags")["models"] if m["name"]==MODEL]
    if len(tags)!=1 or tags[0]["digest"]!=DIGEST or api("/api/ps")["models"]:
        raise RuntimeError("Modelo divergente ou Ollama ocupado")
    textdocs={k:v.decode("utf-8-sig") for k,v in docs.items()}
    lexdocs={k:collections.Counter(b.tokens(v)) for k,v in textdocs.items()}
    df=collections.Counter(t for doc in lexdocs.values() for t in doc)
    avg=statistics.mean(sum(doc.values()) for doc in lexdocs.values())
    segments=[(k,t) for k,txt in textdocs.items() for t in chunks(txt)]
    if len(segments)>600:
        raise RuntimeError("Quantidade de chunks excede orçamento")
    vectors=collections.defaultdict(list)
    t0=time.perf_counter()
    for i in range(0,len(segments),4):
        group=segments[i:i+4]
        for (key,_),v in zip(group,embed([t for _,t in group]),strict=True):
            vectors[key].append(v)
        if i%40==0:
            print("Chunks processados: "+str(min(i+4,len(segments)))+"/"+str(len(segments)),
                  file=__import__("sys").stderr,flush=True)
    index_seconds=round(time.perf_counter()-t0,3)
    rows=[]
    for case in cases:
        key=(case["repo"],case["path"])
        if key not in docs:
            raise RuntimeError("Rótulo ausente")
        start=time.perf_counter()
        q=embed([case["query"]])[0]
        vrank=sorted(vectors,key=lambda k:(-max(sum(a*b for a,b in zip(q,v)) for v in vectors[k]),k))
        lrank=b.rank(case["query"],lexdocs,df,avg)
        hrank=rrf(lrank,vrank)
        rows.append({"id":case["id"],"lexical":position(lrank,key),"vetorial":position(vrank,key),
                     "hibrido":position(hrank,key),"ms":round((time.perf_counter()-start)*1000,3)})
    report={"status":"preliminar-dev-nao-holdout" if args.dataset=="dev" else "candidato-holdout-sem-revisao-independente","model":MODEL,"digest":DIGEST,"num_ctx":2048,
            "snapshots":manifest,"documents":len(docs),"categories":dict(categories),
            "corpus_bytes":sum(map(len,docs.values())),"chunks":len(segments),"chunk_max_chars":MAX_CHARS,
            "security_scan":security,"queries":len(rows),
            "query_sha256":hashlib.sha256(dataset.read_bytes()).hexdigest(),
            "index_seconds":index_seconds,"total_seconds":round(time.perf_counter()-started,3),
            "metrics":{k:metrics(rows,k) for k in ("lexical","vetorial","hibrido")},
            "query_p95_ms":sorted(r["ms"] for r in rows)[math.ceil(.95*len(rows))-1],"results":rows}
    print(json.dumps(report,ensure_ascii=True,indent=2))

if __name__=="__main__":
    main()
