"""Mede amostras de RAM do host e VRAM durante o experimento local."""
import ctypes
import json
import os
import pathlib
import statistics
import subprocess
import sys
import time

ROOT=pathlib.Path(__file__).resolve().parents[1]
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
def main():
    if os.name!="nt":raise RuntimeError("Sonda Windows apenas")
    baseline=[]
    for _ in range(5):
        baseline.append(sample());time.sleep(.5)
    if min(s["available_ram_bytes"] for s in baseline)<8*1024**3:
        raise RuntimeError("RAM livre insuficiente para iniciar")
    start=time.perf_counter()
    path=ROOT/".local"/"medicao-recuperacao.json"
    samples=[]
    with path.open("wb") as out:
        with subprocess.Popen([sys.executable,str(ROOT/"scripts"/"benchmark_vetorial_dev.py")],stdout=out,cwd=ROOT) as p:
            while p.poll() is None:
                samples.append({"elapsed_s":round(time.perf_counter()-start,3),**sample()})
                time.sleep(.5)
            code=p.wait()
    if code or not samples:
        print(json.dumps({"scope":"host-shared-observational-aborted","exit_code":code,
                          "baseline":baseline,"samples":samples,"qualification":"NOT_PROVEN"},indent=2))
        raise SystemExit(1)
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
       "benchmark_model_digest":report["digest"],"p95_ms":report["query_p95_ms"]},indent=2))
if __name__=="__main__":main()
