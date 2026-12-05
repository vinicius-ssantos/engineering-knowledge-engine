"""API de contexto KE-M3: autorização fail-closed, exclusão de segredos, auditoria."""
import argparse
import hashlib
import json
import pathlib
import re
import sys
from dataclasses import dataclass, field, asdict
from datetime import datetime, timezone
from typing import List, Optional, Tuple

try:
    import psycopg
except ImportError:
    psycopg = None  # type: ignore

ROOT = pathlib.Path(__file__).resolve().parents[1]

_scripts_dir = str(pathlib.Path(__file__).resolve().parent)
if _scripts_dir not in sys.path:
    sys.path.insert(0, _scripts_dir)

from recuperar_m2_hibrida import (  # noqa: E402
    recuperacao_lexical, recuperacao_vetorial, rrf_fusion, embed, vetor, DIGEST,
)

MAX_RESULTADO = 10
MAX_BYTES_RESPOSTA = 50_000

PADROES_SEGREDO = [
    re.compile(r"-----BEGIN (?:RSA|EC|DSA|OPENSSH|PGP) PRIVATE KEY-----"),
    re.compile(r"\bghp_[A-Za-z0-9]{36}\b"),
    re.compile(r"\bghs_[A-Za-z0-9]{36}\b"),
    re.compile(r"\bghr_[A-Za-z0-9]{36}\b"),
    re.compile(r"\bsk-[A-Za-z0-9]{48}\b"),
    re.compile(r"(?i)\bapi[_-]?key\s*[:=]\s*['\"]?([A-Za-z0-9/+_\-]{20,})['\"]?"),
    re.compile(r"(?i)\b(?:password|passwd)\s*[:=]\s*['\"]?([A-Za-z0-9/+_\-!@#$%^&*]{8,})['\"]?"),
    re.compile(r"(?i)Authorization:\s*Bearer\s+([A-Za-z0-9._\-]{20,})"),
]

PLACEHOLDER_SEGREDO = "[SEGREDO_REMOVIDO]"


@dataclass
class ContextoRequest:
    identidade: str
    escopo: List[str]
    consulta: str
    repositorio: str
    modo: str = "hibrida"
    k_rrf: int = 60
    limite: int = MAX_RESULTADO
    repos_normativos: List[str] = field(default_factory=list)
    arquivo_auditoria: Optional[str] = None


@dataclass
class ContextoChunk:
    repositorio: str
    caminho: str
    conteudo: str
    confiabilidade: str
    commit_sha: str
    linha_inicio: int
    linha_fim: int


@dataclass
class ContextoResponse:
    autorizado: bool
    identidade: str
    repositorio: str
    modo: str
    consulta_hash: str
    timestamp_iso: str
    chunks: List[ContextoChunk]
    total_resultados: int
    segredos_removidos: int
    truncado_por_egress: bool
    erro: Optional[str] = None


def verificar_autorizacao(request: ContextoRequest) -> bool:
    """Autorização fail-closed: identidade e escopo obrigatórios, repo deve estar no escopo."""
    if not request.identidade or not request.identidade.strip():
        return False
    if not request.escopo:
        return False
    return request.repositorio in request.escopo


def excluir_segredos(texto: str) -> Tuple[str, int]:
    """Remove padrões de segredos do texto. Retorna (texto_limpo, contagem_removidos)."""
    n = 0
    for padrao in PADROES_SEGREDO:
        novo, substituicoes = padrao.subn(PLACEHOLDER_SEGREDO, texto)
        n += substituicoes
        texto = novo
    return texto, n


def marcar_confiabilidade(repositorio: str, repos_normativos: List[str]) -> str:
    """Retorna 'normativo' se o repositório está na lista de normativos, senão 'nao_confiavel'."""
    return "normativo" if repositorio in repos_normativos else "nao_confiavel"


def aplicar_limite_egress(
    chunks: List[ContextoChunk], max_bytes: int
) -> Tuple[List[ContextoChunk], bool]:
    """Trunca lista de chunks para não exceder max_bytes de conteúdo total."""
    total = 0
    resultado = []
    for chunk in chunks:
        tamanho = len(chunk.conteudo.encode("utf-8"))
        if total + tamanho > max_bytes:
            return resultado, True
        resultado.append(chunk)
        total += tamanho
    return resultado, False


def auditar(
    arquivo: str,
    identidade: str,
    escopo: List[str],
    repositorio: str,
    consulta: str,
    total_resultados: int,
    timestamp_iso: str,
    autorizado: bool,
) -> None:
    """Registra entrada de auditoria. Nunca grava a consulta — apenas seu hash SHA-256."""
    entrada = {
        "identidade": identidade,
        "escopo": escopo,
        "repositorio": repositorio,
        "consulta_hash": hashlib.sha256(consulta.encode("utf-8")).hexdigest(),
        "total_resultados": total_resultados,
        "timestamp_iso": timestamp_iso,
        "autorizado": autorizado,
    }
    caminho = pathlib.Path(arquivo)
    caminho.parent.mkdir(parents=True, exist_ok=True)
    with caminho.open("a", encoding="utf-8") as f:
        f.write(json.dumps(entrada, ensure_ascii=False) + "\n")


def consultar(
    conn,
    request: ContextoRequest,
    ollama: str = "http://127.0.0.1:11434",
) -> ContextoResponse:
    """Executa consulta com autorização, exclusão de segredos, marcação e auditoria."""
    timestamp_iso = datetime.now(timezone.utc).isoformat()
    consulta_hash = hashlib.sha256(request.consulta.encode("utf-8")).hexdigest()

    if not verificar_autorizacao(request):
        if request.arquivo_auditoria:
            auditar(request.arquivo_auditoria, request.identidade, request.escopo,
                    request.repositorio, request.consulta, 0, timestamp_iso, False)
        return ContextoResponse(
            autorizado=False,
            identidade=request.identidade,
            repositorio=request.repositorio,
            modo=request.modo,
            consulta_hash=consulta_hash,
            timestamp_iso=timestamp_iso,
            chunks=[],
            total_resultados=0,
            segredos_removidos=0,
            truncado_por_egress=False,
            erro="autorização negada",
        )

    # Recuperação via M2 — evita chamar embed se modo é lexical
    lexical_top = recuperacao_lexical(conn, request.consulta, request.repositorio, limite=1000)

    if request.modo in ("vetorial", "hibrida"):
        v = vetor(embed(ollama, request.consulta))
        vetorial_top = recuperacao_vetorial(conn, v, request.repositorio, limite=1000)
    else:
        vetorial_top = []

    if request.modo == "lexical":
        caminhos_top = lexical_top[:request.limite]
    elif request.modo == "vetorial":
        caminhos_top = vetorial_top[:request.limite]
    else:
        rrf = rrf_fusion(lexical_top, vetorial_top, k=request.k_rrf)
        caminhos_top = [c for c, _ in rrf[:request.limite]]

    # Busca metadados dos chunks selecionados
    chunks_brutos = []
    with conn.cursor() as cur:
        for caminho in caminhos_top:
            cur.execute(
                """SELECT repositorio, caminho, conteudo, commit_sha, linha_inicio, linha_fim
                   FROM fonte_chunk
                   WHERE repositorio = %s AND caminho = %s AND modelo_digest = %s
                   ORDER BY linha_inicio
                   LIMIT 1""",
                (request.repositorio, caminho, DIGEST),
            )
            row = cur.fetchone()
            if row:
                chunks_brutos.append(row)

    # Pós-processamento: exclusão de segredos + marcação de confiabilidade
    total_segredos = 0
    chunks_processados = []
    for repo, caminho, conteudo, commit_sha, linha_inicio, linha_fim in chunks_brutos:
        conteudo_limpo, n = excluir_segredos(conteudo)
        total_segredos += n
        chunks_processados.append(ContextoChunk(
            repositorio=repo,
            caminho=caminho,
            conteudo=conteudo_limpo,
            confiabilidade=marcar_confiabilidade(repo, request.repos_normativos),
            commit_sha=commit_sha,
            linha_inicio=linha_inicio,
            linha_fim=linha_fim,
        ))

    chunks_final, truncado = aplicar_limite_egress(chunks_processados, MAX_BYTES_RESPOSTA)

    if request.arquivo_auditoria:
        auditar(request.arquivo_auditoria, request.identidade, request.escopo,
                request.repositorio, request.consulta, len(chunks_final), timestamp_iso, True)

    return ContextoResponse(
        autorizado=True,
        identidade=request.identidade,
        repositorio=request.repositorio,
        modo=request.modo,
        consulta_hash=consulta_hash,
        timestamp_iso=timestamp_iso,
        chunks=chunks_final,
        total_resultados=len(chunks_final),
        segredos_removidos=total_segredos,
        truncado_por_egress=truncado,
    )


def main():
    parser = argparse.ArgumentParser(description="API de contexto KE-M3")
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--consulta", required=True)
    parser.add_argument("--repositorio", required=True)
    parser.add_argument("--identidade", required=True)
    parser.add_argument("--escopo", required=True, help="Repos autorizados, separados por vírgula")
    parser.add_argument("--repos-normativos", default="", help="Repos normativos, separados por vírgula")
    parser.add_argument("--modo", choices=["lexical", "vetorial", "hibrida"], default="hibrida")
    parser.add_argument("--k-rrf", type=int, default=60)
    parser.add_argument("--ollama", default="http://127.0.0.1:11434")
    parser.add_argument("--arquivo-auditoria", help="Caminho do arquivo de auditoria JSONL")
    args = parser.parse_args()

    request = ContextoRequest(
        identidade=args.identidade,
        escopo=[r.strip() for r in args.escopo.split(",") if r.strip()],
        consulta=args.consulta,
        repositorio=args.repositorio,
        modo=args.modo,
        k_rrf=args.k_rrf,
        repos_normativos=[r.strip() for r in args.repos_normativos.split(",") if r.strip()],
        arquivo_auditoria=args.arquivo_auditoria,
    )

    with psycopg.connect(args.dsn) as conn:
        response = consultar(conn, request, args.ollama)

    print(json.dumps(asdict(response), ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
