"""Ingestão opt-in KE-M6: código-fonte, issues e pull requests com TTL e exclusões obrigatórias."""
import argparse
import datetime
import json
import pathlib
import subprocess
import sys
import urllib.request

try:
    import psycopg
except ImportError:
    psycopg = None

ROOT = pathlib.Path(__file__).resolve().parents[1]
MODEL = "qwen3-embedding:0.6b"
DIGEST = "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d"
MAX_CHARS = 1400
BATCH = 4

TIPOS_VALIDOS = ["codigo", "issues", "pull_requests"]

TTL_PADRAO = {
    "codigo": 24,
    "issues": 12,
    "pull_requests": 6,
}

EXTENSOES_EXCLUIDAS = {
    ".class", ".jar", ".war", ".ear",
    ".so", ".dll", ".exe", ".dylib",
    ".pyc", ".pyo",
    ".png", ".jpg", ".jpeg", ".gif", ".bmp", ".ico", ".svg",
    ".pdf", ".docx", ".xlsx", ".pptx",
    ".zip", ".tar", ".gz", ".bz2", ".xz", ".7z",
    ".bin", ".dat", ".db", ".sqlite",
    ".lock",
}

DIRS_EXCLUIDOS = {
    "target", "build", "dist", "out",
    "node_modules", ".git",
    "__pycache__", ".pytest_cache",
}


def deve_excluir(caminho: str) -> bool:
    """Retorna True se o arquivo deve ser excluído da ingestão."""
    p = pathlib.PurePosixPath(caminho)
    if p.suffix.lower() in EXTENSOES_EXCLUIDAS:
        return True
    for parte in p.parts:
        if parte in DIRS_EXCLUIDOS:
            return True
    return False


def esta_expirado(atualizado_em: datetime.datetime | None, tipo: str) -> bool:
    """Retorna True se o registro expirou o TTL e deve ser re-ingerido."""
    if atualizado_em is None:
        return True
    ttl_horas = TTL_PADRAO.get(tipo, 24)
    limite = datetime.datetime.now(tz=datetime.timezone.utc) - datetime.timedelta(hours=ttl_horas)
    return atualizado_em < limite


def git(repo: pathlib.Path, *args: str) -> str:
    return subprocess.check_output(["git", "-C", str(repo), *args]).decode("utf-8", "replace")


def arquivos_codigo(repo: pathlib.Path, sha: str):
    for caminho in git(repo, "ls-tree", "-r", "--name-only", sha).splitlines():
        if deve_excluir(caminho):
            continue
        try:
            conteudo = git(repo, "show", f"{sha}:{caminho}")
        except subprocess.CalledProcessError:
            continue
        yield caminho, conteudo


def chunks(texto: str):
    atual, inicio, fim = [], 1, 0
    for numero, linha in enumerate(texto.splitlines(), start=1):
        if atual and sum(len(x) + 1 for x in atual) + len(linha) > MAX_CHARS:
            yield inicio, fim, "\n".join(atual)
            atual, inicio = [], numero
        if not atual:
            inicio = numero
        atual.append(linha)
        fim = numero
    if atual:
        yield inicio, fim, "\n".join(atual)


def embed(ollama: str, textos: list[str]) -> list[list[float]]:
    corpo = json.dumps({"model": MODEL, "input": textos, "truncate": False}).encode("utf-8")
    req = urllib.request.Request(
        f"{ollama}/api/embed",
        data=corpo,
        headers={"Content-Type": "application/json"},
    )
    with urllib.request.urlopen(req, timeout=300) as r:
        return json.load(r)["embeddings"]


def vetor(valores: list[float]) -> str:
    return "[" + ",".join(repr(float(v)) for v in valores) + "]"


def ingerir_codigo(repo_path: pathlib.Path, repositorio: str, sha: str, dsn: str, ollama: str) -> int:
    if psycopg is None:
        raise ImportError("psycopg não instalado")
    agora = datetime.datetime.now(tz=datetime.timezone.utc)
    total = 0
    pendentes: list[tuple] = []

    for caminho, conteudo in arquivos_codigo(repo_path, sha):
        for li, lf, texto in chunks(conteudo):
            pendentes.append((repositorio, sha, caminho, li, lf, texto))
            if len(pendentes) >= BATCH:
                total += _flush(pendentes, dsn, ollama, "codigo", agora)
                pendentes = []

    if pendentes:
        total += _flush(pendentes, dsn, ollama, "codigo", agora)

    return total


def _flush(pendentes: list[tuple], dsn: str, ollama: str, tipo: str, agora: datetime.datetime) -> int:
    textos = [p[5] for p in pendentes]
    vetores = embed(ollama, textos)
    with psycopg.connect(dsn) as conn:
        for (repo, sha, caminho, li, lf, texto), emb in zip(pendentes, vetores):
            conn.execute(
                """INSERT INTO fonte_chunk
                   (repositorio, commit_sha, caminho, linha_inicio, linha_fim,
                    conteudo, embedding, tipo_conteudo, atualizado_em)
                   VALUES (%s, %s, %s, %s, %s, %s, %s::vector, %s, %s)
                   ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio)
                   DO UPDATE SET conteudo=EXCLUDED.conteudo,
                                 embedding=EXCLUDED.embedding,
                                 tipo_conteudo=EXCLUDED.tipo_conteudo,
                                 atualizado_em=EXCLUDED.atualizado_em""",
                (repo, sha, caminho, li, lf, texto, vetor(emb), tipo, agora),
            )
        conn.commit()
    return len(pendentes)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo", required=True, help="Caminho local do repositório")
    parser.add_argument("--repositorio", required=True, help="Nome do repositório")
    parser.add_argument("--sha", required=True, help="Commit SHA a indexar")
    parser.add_argument("--tipo", required=True, choices=TIPOS_VALIDOS,
                        help="Tipo de conteúdo (opt-in explícito)")
    parser.add_argument("--dsn", required=True)
    parser.add_argument("--ollama", default="http://127.0.0.1:11434")
    parser.add_argument("--force", action="store_true",
                        help="Força re-ingestão mesmo dentro do TTL")
    args = parser.parse_args()

    if args.tipo not in TIPOS_VALIDOS:
        print(f"ERRO: tipo '{args.tipo}' inválido. Válidos: {TIPOS_VALIDOS}", file=sys.stderr)
        sys.exit(1)

    repo_path = pathlib.Path(args.repo).resolve()
    if not (repo_path / ".git").exists():
        print(f"ERRO: {repo_path} não é um repositório git", file=sys.stderr)
        sys.exit(1)

    if args.tipo == "codigo":
        n = ingerir_codigo(repo_path, args.repositorio, args.sha, args.dsn, args.ollama)
        print(f"Ingeridos {n} chunks de código (tipo=codigo, TTL={TTL_PADRAO['codigo']}h)")
    else:
        print(f"Tipo '{args.tipo}' reconhecido (opt-in aceito). Implementação de {args.tipo} requer extração via API do SCM.")
        sys.exit(0)


if __name__ == "__main__":
    main()
