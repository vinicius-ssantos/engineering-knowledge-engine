"""Sonda local de recursos e latência, apenas com texto sintético."""
import argparse
import json
import math
import statistics
import subprocess
import time
import urllib.request

BASE = "http://127.0.0.1:11434"
MODEL = "qwen3-embedding:0.6b"
QUERIES = ["Autorização de operações em um sistema distribuído.",
           "Distributed systems access control.",
           "Como validar um contrato de integração?",
           "Reproducible tests for an application."]

def api(path, payload=None):
    body = None if payload is None else json.dumps(payload).encode("utf-8")
    request = urllib.request.Request(BASE + path, data=body,
        headers={"Content-Type":"application/json"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return json.load(response)

def gpu():
    try:
        out = subprocess.check_output(["nvidia-smi","--query-gpu=memory.used,memory.free",
                                      "--format=csv,noheader,nounits"], text=True, timeout=5)
        used, free = map(int, out.splitlines()[0].split(","))
        return {"used_mib": used, "free_mib": free}
    except (OSError, ValueError, subprocess.SubprocessError):
        return None

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--num-ctx", type=int, choices=[2048, 4096, 8192])
    args = parser.parse_args()
    tags = [m for m in api("/api/tags")["models"] if m["name"] == MODEL]
    if len(tags) != 1:
        raise RuntimeError("Modelo não instalado; nenhum download automático.")
    if api("/api/ps")["models"]:
        raise RuntimeError("Modelo em uso; não interferir no Ollama compartilhado.")
    baseline = gpu()
    timings, norms = [], []
    loaded = None
    try:
        for i in range(11):
            start = time.perf_counter()
            response = api("/api/embed", {"model": MODEL, "input": QUERIES[i % len(QUERIES)],
                                           "keep_alive": "30s", **({"options": {"num_ctx": args.num_ctx}} if args.num_ctx else {})})
            timings.append(round((time.perf_counter() - start)*1000, 3))
            vectors = response["embeddings"]
            if len(vectors) != 1 or len(vectors[0]) != 1024 or not all(map(math.isfinite, vectors[0])):
                raise RuntimeError("Dimensão ou valores inválidos")
            norm = math.sqrt(sum(n*n for n in vectors[0]))
            if norm <= 0:
                raise RuntimeError("Vetor nulo")
            norms.append(round(norm, 6))
        loaded = next((m for m in api("/api/ps")["models"] if m["name"] == MODEL), None)
        warm = sorted(timings[1:])
        print(json.dumps({"model": MODEL, "digest": tags[0]["digest"], "size_bytes":tags[0]["size"],
            "requested_num_ctx":args.num_ctx,"observed_context_length":loaded.get("context_length") if loaded else None,"dimensions":1024,"samples":len(timings),"cold_ms":timings[0],
            "warm_median_ms":statistics.median(warm),"warm_p95_ms":warm[math.ceil(.95*len(warm))-1],
            "warm_samples_ms":timings[1:],"norm_min":min(norms),"norm_max":max(norms),
            "gpu_before":baseline,"gpu_after":gpu(),"model_loaded":loaded is not None,
            "model_size_vram_bytes":loaded.get("size_vram") if loaded else None,
            "scope":"synthetic-api-smoke-not-retrieval-benchmark"}, indent=2))
    finally:
        # Expiração natural em 30 s; não descarregar modelos de outros usuários.
        pass

if __name__ == "__main__":
    main()
