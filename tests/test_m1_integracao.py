import json
import os
import pathlib
import unittest

try:
    import psycopg
    _PSYCOPG_OK = True
except ImportError:
    psycopg = None  # type: ignore
    _PSYCOPG_OK = False

ROOT = pathlib.Path(__file__).resolve().parents[1]
DSN = os.environ.get("KE_M1_DSN")


@unittest.skipUnless(DSN and _PSYCOPG_OK, "defina KE_M1_DSN e instale psycopg para executar os testes de integração do M1")
class M1IntegracaoTest(unittest.TestCase):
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

    def test_corpus_tem_75_documentos_e_chunks_de_todos_os_repositorios(self):
        inventario = json.loads((ROOT / "benchmark" / "inventario-corpus.json").read_text(encoding="utf-8"))["documents"]
        caminhos = self.consulta("SELECT DISTINCT repositorio, caminho FROM fonte_chunk")
        self.assertEqual({tuple(x) for x in caminhos}, {(d["repository"], d["path"]) for d in inventario})

    def test_commit_e_intervalo_de_linhas_validos(self):
        invalidos = self.consulta(
            "SELECT count(*) FROM fonte_chunk WHERE linha_inicio < 1 OR linha_fim < linha_inicio OR length(commit_sha) <> 40"
        )
        self.assertEqual(invalidos[0][0], 0)

    def test_embedding_tem_1024_dimensoes_com_digest_do_modelo(self):
        dims = self.consulta("SELECT DISTINCT vector_dims(embedding), modelo_digest FROM fonte_chunk")
        self.assertEqual(dims, [(1024, "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d")])

    def test_upsert_nao_duplica_chunk(self):
        antes = self.consulta("SELECT count(*) FROM fonte_chunk")[0][0]
        with self.conn.cursor() as cur:
            cur.execute(
                """INSERT INTO fonte_chunk (repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo, embedding, modelo_digest)
                   SELECT repositorio, commit_sha, caminho, linha_inicio, linha_fim, conteudo, embedding, modelo_digest
                   FROM fonte_chunk ORDER BY id LIMIT 1
                   ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio, linha_fim)
                   DO UPDATE SET conteudo = EXCLUDED.conteudo, embedding = EXCLUDED.embedding, modelo_digest = EXCLUDED.modelo_digest"""
            )
        depois = self.consulta("SELECT count(*) FROM fonte_chunk")[0][0]
        self.assertEqual(antes, depois)

    def test_recuperacao_encontra_fonte_conhecida(self):
        import sys
        sys.path.insert(0, str(ROOT / "scripts"))
        import recuperar_m1 as r
        vetor = r.vetor(r.embed("http://127.0.0.1:11434", "Qual verificação HTTP informa que o processo está vivo sem consultar dependências?"))
        linhas = self.consulta(
            "SELECT caminho FROM fonte_chunk WHERE repositorio = %s ORDER BY embedding <=> %s::vector LIMIT 10",
            ("central-mcp-gateway", vetor),
        )
        self.assertIn("docs/adr/0007-public-endpoint-contract.md", {x[0] for x in linhas})


if __name__ == "__main__":
    unittest.main()
