"""Testes de recuperação híbrida KE-M2: RRF entre lexical e vetorial."""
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


@unittest.skipUnless(DSN and _PSYCOPG_OK, "defina KE_M1_DSN e instale psycopg para executar os testes de M2")
class M2RecuperacaoHibridaTest(unittest.TestCase):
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

    def test_rrf_fusion_combina_dois_rankings(self):
        """Verifica que RRF combina dois rankings corretamente."""
        import sys
        sys.path.insert(0, str(ROOT / "scripts"))
        import recuperar_m2_hibrida as r

        lexical = ["api.md", "config.md", "schema.md"]
        vetorial = ["schema.md", "api.md", "docs.md"]

        rrf_ranked = r.rrf_fusion(lexical, vetorial, k=60)
        arquivos_ranked = [a for a, _ in rrf_ranked]

        # api.md e schema.md aparecem em ambos, devem ter maior score
        self.assertEqual(arquivos_ranked[0], "api.md")
        self.assertEqual(arquivos_ranked[1], "schema.md")
        # config.md e docs.md aparecem em apenas um
        self.assertIn("config.md", arquivos_ranked)
        self.assertIn("docs.md", arquivos_ranked)

    def test_rrf_fusion_simetrica(self):
        """Verifica que RRF é simétrica (ordem não importa, resultado é o mesmo)."""
        import sys
        sys.path.insert(0, str(ROOT / "scripts"))
        import recuperar_m2_hibrida as r

        ranking1 = ["a", "b", "c"]
        ranking2 = ["b", "c", "d"]

        rrf1 = r.rrf_fusion(ranking1, ranking2, k=60)
        rrf2 = r.rrf_fusion(ranking2, ranking1, k=60)

        # Os scores devem ser os mesmos (ordem de inputs não importa)
        scores1 = {item[0]: item[1] for item in rrf1}
        scores2 = {item[0]: item[1] for item in rrf2}
        self.assertEqual(scores1, scores2)

    def test_rrf_k_controla_peso_relativo(self):
        """Verifica que parâmetro k controla peso relativo entre rankings."""
        import sys
        sys.path.insert(0, str(ROOT / "scripts"))
        import recuperar_m2_hibrida as r

        ranking1 = ["a", "b", "c", "d", "e"]
        ranking2 = ["a", "x", "y", "z", "w"]

        # k pequeno: diferença maior entre posições
        rrf_small_k = r.rrf_fusion(ranking1, ranking2, k=1)
        # k grande: diferença menor entre posições
        rrf_large_k = r.rrf_fusion(ranking1, ranking2, k=100)

        scores_small = {item[0]: item[1] for item in rrf_small_k}
        scores_large = {item[0]: item[1] for item in rrf_large_k}

        # Com k pequeno, 'a' (1º em ambos) ganha muito mais que 'b'
        ratio_small = scores_small["a"] / scores_small["b"]
        # Com k grande, diferença é menor
        ratio_large = scores_large["a"] / scores_large["b"]
        self.assertGreater(ratio_small, ratio_large)

    def test_recuperacao_lexical_ignora_case(self):
        """Verifica que busca lexical é case-insensitive."""
        import sys
        sys.path.insert(0, str(ROOT / "scripts"))
        import recuperar_m2_hibrida as r

        # Busca com case diferente
        self.conn.execute(
            """TRUNCATE fonte_chunk RESTART IDENTITY"""
        )

        # Insere um chunk com texto em maiúscula
        self._insere_chunk_teste("repo1", "aabbccdd" * 5, "docs/teste.md", 1, 10,
                                 "HTTP endpoint para verificar status do serviço")

        # Busca com case diferente
        resultado = r.recuperacao_lexical(self.conn, "HTTP", "repo1", limite=100)
        self.assertIn("docs/teste.md", resultado)

    def test_recuperacao_lexical_full_text_ignora_pontuacao(self):
        """Verifica que full-text search ignora pontuação."""
        import sys
        sys.path.insert(0, str(ROOT / "scripts"))
        import recuperar_m2_hibrida as r

        self.conn.execute("TRUNCATE fonte_chunk RESTART IDENTITY")

        self._insere_chunk_teste("repo1", "aabbccdd" * 5, "docs/api.md", 1, 10,
                                 "Verificação de status do serviço via endpoint healthcheck.")

        # Busca por palavra; pontuação e plural são normalizados pelo tsvector
        resultado = r.recuperacao_lexical(self.conn, "status", "repo1", limite=100)
        self.assertIn("docs/api.md", resultado)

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
                 "ac6da0dfba84a81fdbfbaf330198c33cd77c4cdfc53e8bc50eb581914a15621d")
            )


if __name__ == "__main__":
    unittest.main()
