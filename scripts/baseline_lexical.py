"""Baseline lexical BM25 offline, por arquivo. Não é serviço de produção."""
import collections
import hashlib
import json
import math
import pathlib
import re
import statistics
import subprocess
import time
import unicodedata

ROOT = pathlib.Path(__file__).resolve().parents[1]
DATA = ROOT / "benchmark"
PILOT = ROOT / ".local" / "pilot"
PATTERN = re.compile(r"(docs/adr/[0-9]+[^/]*\.md|openspec/specs/[^/]+/spec\.md|docs/standards/(autonomy|contract-alignment|multi-agent-collaboration|pilot-measurement|portable-role-skills|role-proposal-output|task-lifecycle|versioned-contracts)\.md)")

def tokens(text):
    normalized = unicodedata.normalize("NFKD", text.casefold())
    return re.findall(r"[a-z0-9]+", "".join(c for c in normalized if not unicodedata.combining(c)))

def git(repo, *args):
    return subprocess.check_output(["git", "-C", str(repo), *args], stderr=subprocess.PIPE)

def load(manifest):
    docs = {}
    for name, sha in manifest.items():
        repo = PILOT / name
        if git(repo, "rev-parse", "HEAD").decode().strip() != sha:
            raise RuntimeError("Snapshot divergente: " + name)
        for raw in git(repo, "ls-tree", "-r", "-z", sha).split(b"\0"):
            if not raw:
                continue
            header, path = raw.decode("utf-8").split("\t", 1)
            mode, kind, blob = header.split()
            if mode != "100644" or kind != "blob" or not PATTERN.fullmatch(path):
                continue
            data = git(repo, "cat-file", "blob", blob)
            if len(data) > 256 * 1024:
                raise RuntimeError("Documento excede limite: " + path)
            docs[(name, path)] = collections.Counter(tokens(data.decode("utf-8-sig")))
    return docs

def rank(query, docs, df, avg):
    terms = set(tokens(query))
    scores = []
    for key, doc in docs.items():
        length = sum(doc.values())
        score = 0.0
        for term in terms:
            tf = doc[term]
            if tf:
                idf = math.log(1 + (len(docs) - df[term] + 0.5) / (df[term] + 0.5))
                score += idf * tf * 2.2 / (tf + 1.2 * (0.25 + 0.75 * length / avg))
        if score > 0:
            scores.append((score, key))
    return [key for _, key in sorted(scores, key=lambda x: (-x[0], x[1]))]

def main():
    manifest = json.loads((DATA / "snapshots.json").read_text(encoding="utf-8"))
    cases = json.loads((DATA / "consultas-dev.json").read_text(encoding="utf-8"))
    started = time.perf_counter()
    docs = load(manifest)
    load_seconds = time.perf_counter() - started
    df = collections.Counter(term for doc in docs.values() for term in doc)
    avg = statistics.mean(sum(doc.values()) for doc in docs.values())
    assert len(cases) == 50 and len({c["id"] for c in cases}) == 50
    results = []
    for c in cases:
        target = (c["repo"], c["path"])
        if target not in docs:
            raise RuntimeError("Rótulo ausente: " + c["id"])
        start = time.perf_counter()
        ranked = rank(c["query"], docs, df, avg)
        elapsed = (time.perf_counter() - start) * 1000
        position = ranked.index(target) + 1 if target in ranked else None
        results.append({"id": c["id"], "rank": position, "ms": round(elapsed, 3)})
    times = sorted(r["ms"] for r in results)
    report = {"status": "preliminar-dev-nao-holdout", "snapshots": manifest,
        "documents": len(docs), "queries": len(results),
        "hits_at_10": sum(r["rank"] is not None and r["rank"] <= 10 for r in results),
        "mrr": round(statistics.mean(1/r["rank"] if r["rank"] else 0 for r in results), 4),
        "p95_ms": times[math.ceil(len(times)*0.95)-1],
        "load_seconds": round(load_seconds, 3), "results": results,
        "query_sha256": hashlib.sha256((DATA / "consultas-dev.json").read_bytes()).hexdigest()}
    print(json.dumps(report, ensure_ascii=False, indent=2))

if __name__ == "__main__":
    main()
