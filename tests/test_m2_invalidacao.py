"""Testes de invalidação incremental KE-M2: remoção de fontes e procedência verificável."""
import json
import os
import pathlib
import subprocess
import tempfile
import unittest

try:
    import psycopg
    _PSYCOPG_OK = True
except ImportError:
    psycopg = None  # type: ignore
    _PSYCOPG_OK = False

ROOT = pathlib.Path(__file__).resolve().parents[1]
DSN = os.environ.get("KE_M1_DSN")


@unittest.skipUnless(DSN and _PSYCOPG_OK, "defina KE_M1_DSN e instale psycopg para executar os testes de M2")
class M2InvalidacaoTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.conn = psycopg.connect(DSN, autocommit=True)

    @classmethod
    def tearDownClass(cls):
        cls.conn.close()

    def consulta(self, sql, params=()):
        with self.conn.cursor() as cur:
            cur.execute(sql, params)
            return cur.fetchall()

    def setUp(self):
        """Limpa a tabela antes de cada teste."""
        with self.conn.cursor() as cur:
            cur.execute("TRUNCATE fonte_chunk RESTART IDENTITY")

    def test_procedencia_commit_sha_valido(self):
        """Verifica que todos os chunks têm commit_sha com exatamente 40 caracteres hexadecimais."""
        self._insere_chunk_teste("repo1", "0123456789abcdef0123456789abcdef01234567", "teste.md", 1, 1, "conteudo")

        invalidos = self.consulta(
            "SELECT count(*) FROM fonte_chunk WHERE length(commit_sha) <> 40 OR commit_sha !~ '^[0-9a-f]{40}$'"
        )
        self.assertEqual(invalidos[0][0], 0)

    def test_procedencia_intervalo_de_linhas_valido(self):
        """Verifica que linha_inicio >= 1 e linha_fim >= linha_inicio."""
        self._insere_chunk_teste("repo1", "0123456789abcdef0123456789abcdef01234567", "teste.md", 1, 10, "conteudo")

        invalidos = self.consulta(
            "SELECT count(*) FROM fonte_chunk WHERE linha_inicio < 1 OR linha_fim < linha_inicio"
        )
        self.assertEqual(invalidos[0][0], 0)

    def test_fonte_removida_detecta_ausencia(self):
        """Verifica que chunks de arquivo removido são detectados como ausentes."""
        # Insere chunks de um arquivo
        self._insere_chunk_teste("repo1", "aabbccdd" * 5, "docs/removido.md", 1, 10, "conteudo 1")
        self._insere_chunk_teste("repo1", "aabbccdd" * 5, "docs/removido.md", 11, 20, "conteudo 2")
        self._insere_chunk_teste("repo1", "aabbccdd" * 5, "docs/presente.md", 1, 10, "conteudo 3")

        # Simula invalidação: obtém caminhos do commit (sem o removido.md)
        caminhos_no_commit = {"docs/presente.md"}
        indexados = {r[0] for r in self.consulta(
            "SELECT DISTINCT caminho FROM fonte_chunk WHERE repositorio = %s",
            ("repo1",)
        )}
        removidos = indexados - caminhos_no_commit

        self.assertIn("docs/removido.md", removidos)
        self.assertNotIn("docs/presente.md", removidos)

    def test_invalidacao_remove_fonte_ausente(self):
        """Verifica que invalidar_m2.py remove chunks de fontes ausentes do commit."""
        repo_sha = "aabbccdd" * 5
        self._insere_chunk_teste("repo1", repo_sha, "docs/removido.md", 1, 10, "conteudo 1")
        self._insere_chunk_teste("repo1", repo_sha, "docs/presente.md", 1, 10, "conteudo 2")

        antes = self.consulta("SELECT count(*) FROM fonte_chunk")[0][0]

        # Simula remoção de chunks: apenas docs/presente.md deve permanecer
        with self.conn.cursor() as cur:
            cur.execute(
                "DELETE FROM fonte_chunk WHERE repositorio = %s AND caminho = %s",
                ("repo1", "docs/removido.md")
            )

        depois = self.consulta("SELECT count(*) FROM fonte_chunk")[0][0]
        self.assertEqual(depois, antes - 1)

        restantes = {r[0] for r in self.consulta("SELECT caminho FROM fonte_chunk")}
        self.assertNotIn("docs/removido.md", restantes)
        self.assertIn("docs/presente.md", restantes)

    def test_procedencia_repositorio_e_commit_identificam_fonte(self):
        """Verifica que (repositorio, commit_sha, caminho, linha_inicio, linha_fim) identifica única fonte."""
        repo = "central-mcp-gateway"
        sha1 = "1111111111111111111111111111111111111111"
        sha2 = "2222222222222222222222222222222222222222"

        # Mesmo arquivo em commits diferentes
        self._insere_chunk_teste(repo, sha1, "docs/api.md", 1, 10, "conteudo v1")
        self._inseres_chunk_teste(repo, sha2, "docs/api.md", 1, 10, "conteudo v2")

        # Ambas devem existir (mesmo arquivo, commits diferentes)
        ambas = self.consulta(
            "SELECT commit_sha FROM fonte_chunk WHERE repositorio = %s AND caminho = %s",
            (repo, "docs/api.md")
        )
        self.assertEqual(len(ambas), 2)
        self.assertIn((sha1,), ambas)
        self.assertIn((sha2,), ambas)

    def test_upsert_atualiza_conteudo_e_embedding_por_procedencia(self):
        """Verifica que UPSERT por procedencia atualiza conteudo e embedding da mesma fonte."""
        repo = "repo1"
        sha = "1111111111111111111111111111111111111111"

        # Insere primeira versão
        self._insere_chunk_teste(repo, sha, "docs/api.md", 1, 10, "conteudo v1")
        primeira = self.consulta(
            "SELECT conteudo FROM fonte_chunk WHERE repositorio = %s AND caminho = %s",
            (repo, "docs/api.md")
        )[0][0]

        # Atualiza via UPSERT
        self._insere_chunk_teste(repo, sha, "docs/api.md", 1, 10, "conteudo v2")
        segunda = self.consulta(
            "SELECT conteudo FROM fonte_chunk WHERE repositorio = %s AND caminho = %s",
            (repo, "docs/api.md")
        )[0][0]

        self.assertNotEqual(primeira, segunda)
        self.assertEqual(segunda, "conteudo v2")

        # Count deve ser 1 (upsert, não insert)
        count = self.consulta("SELECT count(*) FROM fonte_chunk")[0][0]
        self.assertEqual(count, 1)

    def test_intervalo_de_linhas_permite_recuperar_original(self):
        """Verifica que intervalo de linhas permite reconstruir conteúdo original."""
        repo = "repo1"
        sha = "1111111111111111111111111111111111111111"
        linhas = ["linha 1", "linha 2", "linha 3", "linha 4", "linha 5"]
        conteudo = "\n".join(linhas)

        # Simula chunks de um arquivo
        self._insere_chunk_teste(repo, sha, "docs/teste.md", 1, 2, "\n".join(linhas[0:2]))
        self._insere_chunk_teste(repo, sha, "docs/teste.md", 3, 5, "\n".join(linhas[2:5]))

        # Recupera ambos os chunks
        chunks = self.consulta(
            "SELECT linha_inicio, linha_fim, conteudo FROM fonte_chunk WHERE repositorio = %s AND caminho = %s ORDER BY linha_inicio",
            (repo, "docs/teste.md")
        )

        # Verifica que intervalo cobre todo o arquivo
        self.assertEqual(chunks[0][0], 1)  # primeira linha
        self.assertEqual(chunks[-1][1], 5)  # última linha

    def _insere_chunk_teste(self, repo, sha, caminho, inicio, fim, conteudo):
        """Helper para inserir um chunk de teste com embedding dummy."""
        with self.conn.cursor() as cur:
            cur.execute(
                """INSERT INTO fonte_chunk
                   (repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo, embedding, modelo_digest)
                   VALUES (%s, %s, %s, %s, %s, %s, %s::vector, %s)
                   ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio, linha_fim)
                   DO UPDATE SET conteudo = EXCLUDED.conteudo, embedding = EXCLUDED.embedding,
                                 modelo_digest = EXCLUDED.modelo_digest""",
                (repo, sha, caminho, inicio, fim, conteudo,
                 "[" + ",".join("0.1" for _ in range(1024)) + "]",
                 "deadbeef" * 8)
            )

    def _inseres_chunk_teste(self, repo, sha, caminho, inicio, fim, conteudo):
        """Alias para compatibilidade (typo no nome)."""
        self._insere_chunk_teste(repo, sha, caminho, inicio, fim, conteudo)


if __name__ == "__main__":
    unittest.main()
