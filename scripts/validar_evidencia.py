"""Valida consistência do artefato; não reproduz corpus privado em CI."""
import hashlib
import json
from pathlib import Path

base = Path(__file__).resolve().parents[1] / "benchmark"
cases = json.loads((base / "consultas-dev.json").read_text(encoding="utf-8"))
snapshots = json.loads((base / "snapshots.json").read_text(encoding="utf-8"))
result = json.loads((base / "resultado-dev.json").read_text(encoding="utf-8"))
assert len(cases) == len({c["id"] for c in cases}) == 50
assert result["snapshots"] == snapshots and result["queries"] == 50
assert result["query_sha256"] == hashlib.sha256((base / "consultas-dev.json").read_bytes()).hexdigest()
assert {x["id"] for x in result["results"]} == {x["id"] for x in cases}
assert result["hits_at_10"] == sum(x["rank"] is not None and x["rank"] <= 10 for x in result["results"])
assert result["status"] == "preliminar-dev-nao-holdout"
print("Evidência preliminar consistente; reprodução do corpus privado não realizada em CI.")
