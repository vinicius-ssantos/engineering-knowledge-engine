"""Medição observacional do host Windows, sem iniciar serviços compartilhados."""
import argparse
import ctypes
import json
import os
import pathlib
import shutil
import statistics
import subprocess
import sys
import time
import urllib.request

ROOT=pathlib.Path(__file__).resolve().parents[1]
GIB=1024**3
MIN_START_RAM=8*GIB
MIN_RUN_RAM=4*GIB
MIN_DISK=15*GIB
MODEL="qwen3-embedding:0.6b"
DIGEST="ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d"

class Memory(ctypes.Structure):
    _fields_=[("length",ctypes.c_ulong),("load",ctypes.c_ulong)]+[(k,ctypes.c_ulonglong) for k in
      ("total","available","total_page","avail_page","total_virtual","avail_virtual","avail_extended")]

def sample():
    m=Memory();m.length=ctypes.sizeof(m)
    if not ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(m)):
        raise RuntimeError("RAM indisponível")
    gpu=subprocess.check_output(["nvidia-smi","--query-gpu=memory.used,memory.free","--format=csv,noheader,nounits"],text=True,timeout=5)
    used,free=map(int,gpu.splitlines()[0].split(","))
    return {"available_ram_bytes":m.available,"gpu_used_mib":used,"gpu_free_mib":free}

def ollama_state():
    try:
        # GET apenas, sem inicialização ou download.
        with urllib.request.urlopen("http://127.0.0.1:11434/api/ps",timeout=3) as r:
            running=json.load(r)["models"]
        with urllib.request.urlopen("http://127.0.0.1:11434/api/tags",timeout=3) as r:
            tags=json.load(r)["models"]
        return {"online":True,"idle":not running,"model_match":any(
            m["name"]==MODEL and m["digest"]==DIGEST for m in tags)}
    except (OSError,ValueError,KeyError,TypeError):
        return {"online":False,"idle":False,"model_match":False}

def blockers(baseline, disk, state):
    result=[]
    if not baseline or min(s["available_ram_bytes"] for s in baseline)<MIN_START_RAM:
        result.append("RAM_START_BELOW_8_GIB")
    if disk<MIN_DISK:
        result.append("DISK_BELOW_15_GIB")
    if not state["online"]:
        result.append("OLLAMA_UNAVAILABLE")
    elif not state["idle"]:
        result.append("OLLAMA_BUSY")
    elif not state["model_match"]:
        result.append("MODEL_DIGEST_MISMATCH")
    return result

def report_preflight(baseline,disk,state):
    reasons=blockers(baseline,disk,state)
    return {"scope":"host-shared-observational-preflight","status":"BLOCKED" if reasons else "READY",
            "qualification":"NOT_PROVEN","baseline":baseline,"disk_free_bytes":disk,
            "ollama":state,"blockers":reasons,"benchmark_started":False,
            "thresholds":{"start_ram_bytes":MIN_START_RAM,"run_ram_bytes":MIN_RUN_RAM,"disk_bytes":MIN_DISK}}

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--preflight-only",action="store_true")
    args=parser.parse_args()
    if os.name!="nt":raise RuntimeError("Sonda Windows apenas")
    baseline=[]
    for _ in range(5):
        baseline.append(sample());time.sleep(.5)
    pre=report_preflight(baseline,shutil.disk_usage(ROOT).free,ollama_state())
    if pre["blockers"] or args.preflight_only:
        print(json.dumps(pre,indent=2,ensure_ascii=True))
        return 2 if pre["blockers"] else 0
    start=time.perf_counter()
    path=ROOT/".local"/"medicao-recuperacao.json"
    samples=[]
    reason=None
    with path.open("wb") as out:
        with subprocess.Popen([sys.executable,str(ROOT/"scripts"/"benchmark_vetorial_dev.py")],stdout=out,cwd=ROOT) as p:
            try:
                while p.poll() is None:
                    s={"elapsed_s":round(time.perf_counter()-start,3),**sample()}
                    samples.append(s)
                    if s["available_ram_bytes"]<MIN_RUN_RAM:
                        reason="RAM_RUN_BELOW_4_GIB"
                        break
                    if time.perf_counter()-start>180:
                        reason="BENCHMARK_TIMEOUT"
                        break
                    time.sleep(.5)
            except (OSError,RuntimeError,ValueError,subprocess.SubprocessError):
                reason="SAMPLING_FAILED"
            finally:
                if p.poll() is None:
                    p.terminate()
                    try:p.wait(timeout=5)
                    except subprocess.TimeoutExpired:
                        p.kill();p.wait(timeout=5)
                code=p.returncode
    if reason or code or not samples:
        print(json.dumps({"scope":"host-shared-observational-aborted","status":"ABORTED",
                          "reason":reason or "BENCHMARK_FAILED","exit_code":code,
                          "baseline":baseline,"samples":samples,"qualification":"NOT_PROVEN"},indent=2))
        return 1
    try:
        report=json.loads(path.read_text(encoding="utf-8"))
        base_ram=statistics.median(s["available_ram_bytes"] for s in baseline)
        base_gpu=statistics.median(s["gpu_used_mib"] for s in baseline)
        min_ram=min(s["available_ram_bytes"] for s in samples)
        max_gpu=max(s["gpu_used_mib"] for s in samples)
        print(json.dumps({"scope":"host-shared-observational-not-isolated","baseline":baseline,"samples":samples,
           "host_ram_available_baseline_median_bytes":int(base_ram),"host_ram_available_min_bytes":min_ram,
           "host_ram_available_drop_bytes":int(max(0,base_ram-min_ram)),
           "gpu_used_baseline_median_mib":base_gpu,"gpu_used_peak_sample_mib":max_gpu,
           "gpu_used_increase_mib":max(0,max_gpu-base_gpu),
           "benchmark_metrics":report["metrics"],"benchmark_queries":report["queries"],
           "benchmark_query_sha256":report["query_sha256"],"snapshots":report["snapshots"],
           "benchmark_model_digest":report["digest"],"p95_ms":report["query_p95_ms"],
           "qualification":"NOT_PROVEN"},indent=2))
    except (OSError,ValueError,KeyError,TypeError):
        print(json.dumps({"scope":"host-shared-observational-aborted","status":"ABORTED",
                          "reason":"INVALID_BENCHMARK_REPORT","baseline":baseline,"samples":samples,
                          "qualification":"NOT_PROVEN"},indent=2))
        return 1
    return 0

if __name__=="__main__":sys.exit(main())
