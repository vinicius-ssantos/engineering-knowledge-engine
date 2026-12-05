"""Avaliação de escopo KE-M6: adoção condicional de inteligência multirrepositório."""
import argparse
import json
import pathlib

ROOT = pathlib.Path(__file__).resolve().parents[1]

# Tipos de conteúdo candidatos à expansão
CONTEUDOS_CANDIDATOS = ["codigo", "issues", "pull_requests"]

# Exclusões obrigatórias (nunca indexar)
EXCLUSOES_OBRIGATORIAS = [
    "artefatos_compilados",
    "binarios",
    "fixtures_com_segredos",
    "arquivos_gerados",
]

# Ameaças por tipo de conteúdo
MODELO_AMEACAS = {
    "codigo": [
        "prompt_injection_via_comentarios",
        "segredos_em_codigo_fonte",
        "dados_sensiveis_em_strings_de_teste",
    ],
    "issues": [
        "conteudo_nao_revisado_de_terceiros",
        "dados_pessoais_em_relatos_de_bug",
        "segredos_inadvertidamente_postados",
    ],
    "pull_requests": [
        "diff_contem_segredos_temporarios",
        "conteudo_de_branch_nao_mesclado",
        "conflito_entre_versoes_no_diff",
    ],
}

# Requisitos de custo e atualidade (TTL = time-to-live)
REQUISITOS_CUSTO = {
    "ram_incremental_max_gib": 4,
    "disco_incremental_max_gib": 10,
    "ttl_maximo_horas": 24,
    "impacto_ci_max_pct": 5,
}

# Condições para adoção condicional
CONDICOES_ADOCAO = [
    "operador_opta_explicitamente_por_tipo_de_conteudo",
    "modelo_de_ameacas_revisado_e_aceito",
    "evidencia_de_valor_incremental_mensuravel",
    "custo_de_recursos_dentro_dos_limites",
    "ttl_de_atualizacao_definido_e_respeitado",
    "exclusoes_obrigatorias_aplicadas",
]


def verificar_prereq_m5(decisao_m5: dict) -> dict:
    """Verifica se pré-condição M5 está satisfeita."""
    decisao = decisao_m5.get("decisao")
    return {
        "satisfeita": decisao == "GO",
        "decisao_m5": decisao,
        "estrategia_recomendada": decisao_m5.get("estrategia_recomendada"),
    }


def avaliar_conteudo(tipo: str) -> dict:
    """Avalia um tipo de conteúdo candidato."""
    return {
        "tipo": tipo,
        "ameacas": MODELO_AMEACAS.get(tipo, []),
        "mitigacoes_necessarias": [
            "exclusao_de_segredos_via_m3",
            "marcacao_nao_confiavel_via_m3",
            "ttl_de_atualizacao",
        ],
        "aprovado_para_adocao_condicional": tipo in CONTEUDOS_CANDIDATOS,
    }


def calcular_custo_estimado(n_repos: int, tipo: str) -> dict:
    """Estimativa de custo incremental por repo e tipo."""
    # Estimativas baseadas em corpus de documentação M1 (241 chunks / 4 repos = ~60 chunks/repo)
    # Código: ~3x mais chunks que docs; Issues/PRs: ~1.5x
    multiplicadores = {"codigo": 3.0, "issues": 1.5, "pull_requests": 2.0}
    chunks_por_repo_docs = 60
    mult = multiplicadores.get(tipo, 1.0)
    chunks_estimados = int(chunks_por_repo_docs * mult * n_repos)

    # Memória estimada: ~4KB por chunk em pgvector (1024 floats × 4 bytes = 4096 bytes)
    ram_mb = chunks_estimados * 4 / 1024
    dentro_do_limite = ram_mb <= REQUISITOS_CUSTO["ram_incremental_max_gib"] * 1024

    return {
        "tipo": tipo,
        "n_repos": n_repos,
        "chunks_estimados": chunks_estimados,
        "ram_incremental_mb": round(ram_mb, 2),
        "dentro_do_limite_ram": dentro_do_limite,
    }


def avaliar_m6(decisao_m5: dict, n_repos: int = 4) -> dict:
    """
    Avalia se M6 pode ser adotado condicionalmente com base em M5 e critérios definidos.

    Retorna sempre CONDICIONAL (nunca GO automático): M6 requer decisão explícita do operador.
    """
    prereq = verificar_prereq_m5(decisao_m5)

    if not prereq["satisfeita"]:
        return {
            "recomendacao": "BLOQUEADO",
            "motivo": f"M5 não qualificado (decisao={prereq['decisao_m5']})",
            "prereq_m5": prereq,
        }

    conteudos_avaliados = {t: avaliar_conteudo(t) for t in CONTEUDOS_CANDIDATOS}
    custos = {t: calcular_custo_estimado(n_repos, t) for t in CONTEUDOS_CANDIDATOS}
    custo_total_ok = all(c["dentro_do_limite_ram"] for c in custos.values())

    return {
        "recomendacao": "CONDICIONAL",
        "prereq_m5": prereq,
        "conteudos_candidatos": conteudos_avaliados,
        "exclusoes_obrigatorias": EXCLUSOES_OBRIGATORIAS,
        "modelo_ameacas": MODELO_AMEACAS,
        "custo_estimado": custos,
        "custo_dentro_dos_limites": custo_total_ok,
        "requisitos_custo": REQUISITOS_CUSTO,
        "condicoes_para_adocao": CONDICOES_ADOCAO,
        "nota": (
            "M6 não é GO automático. Cada tipo de conteúdo requer opt-in explícito, "
            "modelo de ameaças aceito e evidência de valor incremental antes da adoção."
        ),
    }


def main():
    parser = argparse.ArgumentParser(description="Avaliação de escopo KE-M6")
    parser.add_argument("--decisao-m5", default=str(ROOT / "benchmark" / "decisao-m5.json"))
    parser.add_argument("--n-repos", type=int, default=4)
    parser.add_argument("--saida", default=str(ROOT / "benchmark" / "decisao-m6.json"))
    args = parser.parse_args()

    decisao_m5 = json.loads(pathlib.Path(args.decisao_m5).read_text(encoding="utf-8"))
    resultado = avaliar_m6(decisao_m5, n_repos=args.n_repos)

    pathlib.Path(args.saida).write_text(
        json.dumps(resultado, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    print(json.dumps(resultado, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
