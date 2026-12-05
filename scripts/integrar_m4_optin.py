"""Integração opt-in KE-M4: motor de conhecimento como fonte adicional via Gateway."""
import argparse
import json
import pathlib
import sys
from dataclasses import dataclass, asdict
from typing import Dict, List, Optional

ROOT = pathlib.Path(__file__).resolve().parents[1]

_scripts_dir = str(pathlib.Path(__file__).resolve().parent)
if _scripts_dir not in sys.path:
    sys.path.insert(0, _scripts_dir)

from recuperar_m3_api import ContextoRequest, consultar  # noqa: E402

DEFAULT_OPTIN = False  # Desabilitado por padrão — opt-in explícito por consumidor/agente


@dataclass
class ResultadoFonte:
    caminho: str
    conteudo: str
    confiabilidade: str
    fonte: str   # "github" | "ke"
    repositorio: str


def integrar(
    resultados_github: List[Dict],
    ke_request: ContextoRequest,
    conn=None,
    ollama: str = "http://127.0.0.1:11434",
    optin: bool = DEFAULT_OPTIN,
) -> List[ResultadoFonte]:
    """
    Combina resultados do GitHub com motor de conhecimento (opt-in).

    - GitHub é sempre o caminho primário e aparece primeiro.
    - KE é complementar e só é chamado quando optin=True.
    - Se KE indisponível (conn=None, exceção) ou não autorizado: retorna apenas GitHub,
      sem erro visível ao consumidor.
    - Autorização herdada de M3 sem ampliar escopo.
    """
    caminhos_vistos: set = set()
    resultado: List[ResultadoFonte] = []

    for r in resultados_github:
        caminho = r.get("caminho", r.get("path", ""))
        caminhos_vistos.add(caminho)
        resultado.append(ResultadoFonte(
            caminho=caminho,
            conteudo=r.get("conteudo", r.get("content", "")),
            confiabilidade=r.get("confiabilidade", "nao_confiavel"),
            fonte="github",
            repositorio=r.get("repositorio", r.get("repository", "")),
        ))

    if not optin or conn is None:
        return resultado

    try:
        resp = consultar(conn, ke_request, ollama)
        if not resp.autorizado:
            return resultado  # não amplia escopo
        for chunk in resp.chunks:
            if chunk.caminho not in caminhos_vistos:
                caminhos_vistos.add(chunk.caminho)
                resultado.append(ResultadoFonte(
                    caminho=chunk.caminho,
                    conteudo=chunk.conteudo,
                    confiabilidade=chunk.confiabilidade,
                    fonte="ke",
                    repositorio=chunk.repositorio,
                ))
    except Exception:
        pass  # fallback silencioso — KE indisponível não afeta consumidor

    return resultado


def main():
    parser = argparse.ArgumentParser(description="Integração opt-in KE-M4")
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--consulta", required=True)
    parser.add_argument("--repositorio", required=True)
    parser.add_argument("--identidade", required=True)
    parser.add_argument("--escopo", required=True, help="Repos autorizados, separados por vírgula")
    parser.add_argument("--repos-normativos", default="")
    parser.add_argument("--modo", choices=["lexical", "vetorial", "hibrida"], default="lexical")
    parser.add_argument("--optin", action="store_true", default=False, help="Habilita integração KE")
    parser.add_argument("--ollama", default="http://127.0.0.1:11434")
    args = parser.parse_args()

    import psycopg
    ke_request = ContextoRequest(
        identidade=args.identidade,
        escopo=[r.strip() for r in args.escopo.split(",") if r.strip()],
        consulta=args.consulta,
        repositorio=args.repositorio,
        modo=args.modo,
        repos_normativos=[r.strip() for r in args.repos_normativos.split(",") if r.strip()],
    )

    github_simulado: List[Dict] = []  # em produção: resultado do fetch GitHub

    with psycopg.connect(args.dsn) as conn:
        resultado = integrar(github_simulado, ke_request, conn=conn, ollama=args.ollama,
                             optin=args.optin)

    print(json.dumps([asdict(r) for r in resultado], ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
