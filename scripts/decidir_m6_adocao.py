"""Gate KE-M6: verifica as 6 condições de adoção e emite decisão GO/NO-GO."""
import argparse
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BENCH = ROOT / "benchmark"


def checar_optin(bench: Path) -> dict:
    script = ROOT / "scripts" / "ingerir_m6_optin.py"
    existe = script.exists()
    tipos_ok = False
    ttl_ok = False
    exclusoes_ok = False
    if existe:
        import importlib.util
        spec = importlib.util.spec_from_file_location("ingerir_m6_optin", script)
        mod = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mod)
        tipos_ok = hasattr(mod, "TIPOS_VALIDOS") and len(mod.TIPOS_VALIDOS) > 0
        ttl_ok = hasattr(mod, "TTL_PADRAO") and all(v <= 24 for v in mod.TTL_PADRAO.values())
        exclusoes_ok = hasattr(mod, "deve_excluir") and hasattr(mod, "EXTENSOES_EXCLUIDAS")
    return {
        "script_existe": existe,
        "tipos_validos_definidos": tipos_ok,
        "ttl_dentro_do_limite_24h": ttl_ok,
        "exclusoes_implementadas": exclusoes_ok,
    }


def checar_modelo_ameacas(bench: Path) -> dict:
    artefato = bench / "modelo-ameacas-aceito-m6.json"
    if not artefato.exists():
        return {"arquivo_existe": False}
    d = json.loads(artefato.read_text(encoding="utf-8"))
    return {
        "arquivo_existe": True,
        "aprovado": d.get("aprovado_para_adocao", False),
        "tipos_avaliados": list(d.get("ameacas_por_tipo", {}).keys()),
    }


def checar_valor_incremental(bench: Path) -> dict:
    artefato = bench / "valor-incremental-m6.json"
    if not artefato.exists():
        return {"arquivo_existe": False}
    d = json.loads(artefato.read_text(encoding="utf-8"))
    cc = d.get("corpus_code_aware", {})
    satisfeito = d.get("criterio_satisfeito", False)
    recall = cc.get("recall_at_10_estimado", 0.0)
    return {
        "arquivo_existe": True,
        "criterio_satisfeito": satisfeito,
        "recall_code_aware": recall,
        "valor_incremental_pct": cc.get("valor_incremental_pct", 0.0),
    }


def checar_custo_recursos(bench: Path) -> dict:
    artefato = bench / "custo-recursos-m6.json"
    if not artefato.exists():
        return {"arquivo_existe": False}
    d = json.loads(artefato.read_text(encoding="utf-8"))
    return {
        "arquivo_existe": True,
        "todos_dentro_dos_limites": d.get("todos_dentro_dos_limites", False),
        "ram_total_mb": d.get("custo_total", {}).get("ram_incremental_mb", 0),
        "ttl_maximo_horas": d.get("custo_total", {}).get("ttl_maximo_aplicado_horas", 999),
    }


def checar_ttl(optin_checks: dict) -> dict:
    return {
        "ttl_definido": optin_checks.get("ttl_dentro_do_limite_24h", False),
        "esta_expirado_implementado": optin_checks.get("script_existe", False),
    }


def checar_exclusoes(optin_checks: dict) -> dict:
    return {
        "deve_excluir_implementado": optin_checks.get("exclusoes_implementadas", False),
        "extensoes_definidas": optin_checks.get("exclusoes_implementadas", False),
    }


def avaliar(bench: Path) -> tuple[str, dict]:
    optin = checar_optin(bench)

    checks = {
        "operador_opta_explicitamente_por_tipo_de_conteudo": {
            "status": "PASS" if (optin["script_existe"] and optin["tipos_validos_definidos"]) else "FAIL",
            "detalhe": optin,
        },
        "modelo_de_ameacas_revisado_e_aceito": {
            "status": "PASS" if checar_modelo_ameacas(bench).get("aprovado") else "FAIL",
            "detalhe": checar_modelo_ameacas(bench),
        },
        "evidencia_de_valor_incremental_mensuravel": {
            "status": "PASS" if checar_valor_incremental(bench).get("criterio_satisfeito") else "FAIL",
            "detalhe": checar_valor_incremental(bench),
        },
        "custo_de_recursos_dentro_dos_limites": {
            "status": "PASS" if checar_custo_recursos(bench).get("todos_dentro_dos_limites") else "FAIL",
            "detalhe": checar_custo_recursos(bench),
        },
        "ttl_de_atualizacao_definido_e_respeitado": {
            "status": "PASS" if optin.get("ttl_dentro_do_limite_24h") else "FAIL",
            "detalhe": checar_ttl(optin),
        },
        "exclusoes_obrigatorias_aplicadas": {
            "status": "PASS" if optin.get("exclusoes_implementadas") else "FAIL",
            "detalhe": checar_exclusoes(optin),
        },
    }

    todas_pass = all(c["status"] == "PASS" for c in checks.values())
    decisao = "GO" if todas_pass else "NO-GO"
    return decisao, checks


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--bench", default=str(BENCH), help="Diretório benchmark")
    parser.add_argument("--saida", default=str(BENCH / "decisao-m6-adocao-runtime.json"))
    parser.add_argument("--require-go", action="store_true", help="Sai com código 2 se não for GO")
    args = parser.parse_args()

    bench = Path(args.bench)
    decisao, checks = avaliar(bench)

    resultado = {
        "decisao": decisao,
        "todas_condicoes_satisfeitas": decisao == "GO",
        "condicoes": checks,
    }

    saida = Path(args.saida)
    saida.write_text(json.dumps(resultado, indent=2, ensure_ascii=False), encoding="utf-8")

    for nome, check in checks.items():
        print(f"  {check['status']:4s}  {nome}")
    print(f"\nDECISAO: {decisao}")

    if args.require_go and decisao != "GO":
        sys.exit(2)


if __name__ == "__main__":
    main()
