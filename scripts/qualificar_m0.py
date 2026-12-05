"""Gate local de prontidão KE-M0; não concede autorização nem executa merge."""
import argparse
import hashlib
import json
import subprocess
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
BENCH=ROOT/"benchmark"
VALIDATORS=("validar_evidencia.py","validar_resultado_holdout.py","validar_preflight.py")
EVIDENCE=("snapshots.json","resultado-dev.json","resultado-vetorial-dev.json",
          "consultas-holdout.json","manifesto-holdout.json","resultado-holdout.json",
          "inventario-corpus.json","recursos-m0-interrupcao.json","sonda-ollama-2048.json")

def revisao_automatizada_aprovada(base, hashes):
    try:
        revisao=json.loads((base/"revisao-automatizada-holdout.json").read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return False
    vereditos=revisao.get("vereditos", {})
    return (revisao.get("consultas_sha256")==hashes["consultas-holdout.json"]
        and len(vereditos)==50
        and all(v in ("CORRETO","DUVIDOSO") for v in vereditos.values()))

def evaluate(base, validation, revision, clean):
    def read(name):
        return json.loads((base/name).read_text(encoding="utf-8"))
    hashes={name:hashlib.sha256((base/name).read_bytes()).hexdigest() for name in EVIDENCE}
    local=read("sonda-ollama-2048.json")
    holdout=read("resultado-holdout.json")
    resource=read("recursos-m0-interrupcao.json")
    checks={
        "integridade_artefatos": "PASS" if set(validation)==set(VALIDATORS) and all(x==0 for x in validation.values()) else "FAIL",
        "embedding_real_sintetico": "PASS" if (local["dimensions"]==1024 and local["observed_context_length"]==2048
            and local["model_loaded"] is True and local["digest"]==holdout["digest"]) else "FAIL",
        "avaliacao_separada": "PASS" if holdout["queries"]==50 else "FAIL",
        # Registro de uma limitação, nunca um ranking remoto aprovado.
        "baseline_remoto": "BLOCKED_DOCUMENTADO",
        "revisao_semantica_independente": "PASS" if revisao_automatizada_aprovada(base, hashes) else "NOT_PROVEN",
        "recursos_e_ci": "NOT_PROVEN" if resource["qualification"]=="NOT_PROVEN" else "EVIDENCIA_NAO_QUALIFICADA",
        "vinculo_verificavel_evidencia_produtor": "NOT_PROVEN",
    }
    blockers=[key for key,value in checks.items() if value not in ("PASS","BLOCKED_DOCUMENTADO")]
    if not clean:
        blockers.append("workspace_nao_limpo")
    return {"milestone":"KE-M0","decision":"NO_GO","revision_observed":revision,
            "workspace_clean":clean,"checks":checks,"blockers":blockers,
            "evidence_sha256":hashes,"scope":"prontidao_fundacao_sem_autoridade_operacional",
            "note":"A promoção GO permanece desabilitada até validar evidência de revisão independente e recursos; CI verde não é qualificação."}

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--require-go",action="store_true")
    args=parser.parse_args()
    try:
        revision=subprocess.check_output(["git","rev-parse","HEAD"],cwd=ROOT,text=True).strip()
        clean=not subprocess.check_output(["git","status","--porcelain"],cwd=ROOT,text=True).strip()
        validation={name:subprocess.run([sys.executable,str(ROOT/"scripts"/name)],cwd=ROOT,
                                       capture_output=True,timeout=20).returncode for name in VALIDATORS}
        report=evaluate(BENCH,validation,revision,clean)
        print(json.dumps(report,indent=2,ensure_ascii=True))
        if report["checks"]["integridade_artefatos"]!="PASS" or "FAIL" in report["checks"].values():
            return 1
        return 2 if args.require_go and report["decision"]!="GO" else 0
    except (OSError,ValueError,KeyError,TypeError,subprocess.SubprocessError) as exc:
        print(json.dumps({"milestone":"KE-M0","decision":"NO_GO","error_type":type(exc).__name__}))
        return 1

if __name__=="__main__":sys.exit(main())
