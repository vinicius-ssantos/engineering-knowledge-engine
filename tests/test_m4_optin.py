"""Testes KE-M4: integração opt-in com fallback, deduplicação e autorização preservada."""
import os
import pathlib
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

from integrar_m4_optin import integrar, ResultadoFonte, DEFAULT_OPTIN
from recuperar_m3_api import ContextoRequest, DIGEST

DSN = os.environ.get("KE_M1_DSN")

_GITHUB_SAMPLE = [
    {"caminho": "README.md", "conteudo": "intro do projeto", "repositorio": "repo1",
     "confiabilidade": "normativo"},
    {"caminho": "docs/api.md", "conteudo": "contrato da API", "repositorio": "repo1",
     "confiabilidade": "normativo"},
]

_KE_REQ = ContextoRequest(
    identidade="user1",
    escopo=["repo1"],
    consulta="status",
    repositorio="repo1",
    modo="lexical",
)


class M4OptinTest(unittest.TestCase):
    """Testes unitários — sem banco nem Ollama."""

    def test_default_optin_e_false(self):
        """Flag opt-in deve ser False por padrão."""
        self.assertFalse(DEFAULT_OPTIN)

    def test_flag_desabilitada_retorna_github_intacto(self):
        """Com optin=False, resultado é exatamente o GitHub sem modificação."""
        resultado = integrar(_GITHUB_SAMPLE, _KE_REQ, conn=None, optin=False)
        self.assertEqual(len(resultado), 2)
        self.assertTrue(all(r.fonte == "github" for r in resultado))

    def test_github_e_caminho_primario_e_aparece_primeiro(self):
        """Resultados do GitHub sempre vêm primeiro na lista."""
        resultado = integrar(_GITHUB_SAMPLE, _KE_REQ, conn=None, optin=False)
        for r in resultado:
            self.assertEqual(r.fonte, "github")
        self.assertEqual(resultado[0].caminho, "README.md")

    def test_fallback_conn_none_optin_true_sem_erro(self):
        """Com optin=True mas conn=None (KE indisponível): retorna só GitHub, sem exceção."""
        resultado = integrar(_GITHUB_SAMPLE, _KE_REQ, conn=None, optin=True)
        self.assertEqual(len(resultado), 2)
        self.assertTrue(all(r.fonte == "github" for r in resultado))

    def test_fallback_excecao_ke_retorna_github(self):
        """Se KE lançar exceção: fallback silencioso, apenas GitHub retorna."""
        class ConnBroken:
            def cursor(self):
                raise ConnectionError("KE offline")

        resultado = integrar(_GITHUB_SAMPLE, _KE_REQ, conn=ConnBroken(), optin=True)
        self.assertEqual(len(resultado), 2)
        self.assertTrue(all(r.fonte == "github" for r in resultado))

    def test_github_vazio_optin_false_retorna_vazio(self):
        """GitHub vazio com optin=False retorna lista vazia."""
        resultado = integrar([], _KE_REQ, conn=None, optin=False)
        self.assertEqual(resultado, [])

    def test_rollback_optin_false_remove_ke(self):
        """Desabilitar optin após habilitar restaura comportamento original (só GitHub)."""
        resultado_on = integrar(_GITHUB_SAMPLE, _KE_REQ, conn=None, optin=True)
        resultado_off = integrar(_GITHUB_SAMPLE, _KE_REQ, conn=None, optin=False)
        # Com conn=None, ambos retornam só GitHub — confirma que rollback é instantâneo
        self.assertTrue(all(r.fonte == "github" for r in resultado_on))
        self.assertTrue(all(r.fonte == "github" for r in resultado_off))


@unittest.skipUnless(DSN, "defina KE_M1_DSN para executar os testes de integração de M4")
class M4IntegracaoTest(unittest.TestCase):
    """Testes de integração — requerem banco PostgreSQL (KE_M1_DSN)."""

    @classmethod
    def setUpClass(cls):
        import psycopg
        cls.conn = psycopg.connect(DSN, autocommit=True)

    @classmethod
    def tearDownClass(cls):
        cls.conn.close()

    def setUp(self):
        self.conn.execute("TRUNCATE fonte_chunk RESTART IDENTITY")

    def _insere_chunk(self, repo, sha, caminho, conteudo):
        with self.conn.cursor() as cur:
            cur.execute(
                """INSERT INTO fonte_chunk
                   (repositorio, commit_sha, caminho, linha_inicio, linha_fim,
                    conteudo, embedding, modelo_digest)
                   VALUES (%s, %s, %s, 1, 10, %s, %s::vector, %s)
                   ON CONFLICT (repositorio, commit_sha, caminho, linha_inicio, linha_fim)
                   DO UPDATE SET conteudo = EXCLUDED.conteudo,
                                 embedding = EXCLUDED.embedding,
                                 modelo_digest = EXCLUDED.modelo_digest""",
                (repo, sha, caminho, conteudo,
                 "[" + ",".join("0.1" for _ in range(1024)) + "]",
                 DIGEST),
            )

    def test_optin_habilitado_adiciona_resultado_ke(self):
        """Com optin=True, resultados do KE são adicionados após o GitHub."""
        self._insere_chunk("repo1", "a" * 40, "docs/ke-only.md",
                           "HTTP status endpoint service check")
        req = ContextoRequest(
            identidade="user1", escopo=["repo1"],
            consulta="status", repositorio="repo1", modo="lexical",
        )
        resultado = integrar(_GITHUB_SAMPLE, req, conn=self.conn, optin=True)
        fontes = {r.fonte for r in resultado}
        self.assertIn("github", fontes)
        self.assertIn("ke", fontes)
        # GitHub vem primeiro
        self.assertEqual(resultado[0].fonte, "github")

    def test_optin_desabilitado_nao_adiciona_ke(self):
        """Com optin=False, apenas GitHub retorna mesmo com dados no KE."""
        self._insere_chunk("repo1", "a" * 40, "docs/ke-only.md",
                           "HTTP status endpoint service check")
        req = ContextoRequest(
            identidade="user1", escopo=["repo1"],
            consulta="status", repositorio="repo1", modo="lexical",
        )
        resultado = integrar(_GITHUB_SAMPLE, req, conn=self.conn, optin=False)
        self.assertTrue(all(r.fonte == "github" for r in resultado))
        self.assertEqual(len(resultado), len(_GITHUB_SAMPLE))

    def test_autorizacao_negada_retorna_apenas_github(self):
        """Com escopo errado (repo fora do escopo), KE nega e retorna só GitHub."""
        self._insere_chunk("repo1", "a" * 40, "docs/ke-only.md",
                           "HTTP status endpoint service check")
        req_sem_escopo = ContextoRequest(
            identidade="user1",
            escopo=["repo2"],  # repo1 não está no escopo
            consulta="status",
            repositorio="repo1",
            modo="lexical",
        )
        resultado = integrar(_GITHUB_SAMPLE, req_sem_escopo, conn=self.conn, optin=True)
        self.assertTrue(all(r.fonte == "github" for r in resultado))

    def test_deduplicacao_caminho_github_nao_duplicado(self):
        """Caminho já presente no GitHub não é duplicado pelo KE."""
        # Insere no KE o mesmo caminho que já existe no GitHub
        self._insere_chunk("repo1", "a" * 40, "README.md",
                           "HTTP status endpoint service check")
        req = ContextoRequest(
            identidade="user1", escopo=["repo1"],
            consulta="status", repositorio="repo1", modo="lexical",
        )
        resultado = integrar(_GITHUB_SAMPLE, req, conn=self.conn, optin=True)
        caminhos = [r.caminho for r in resultado]
        # README.md só aparece uma vez (do GitHub)
        self.assertEqual(caminhos.count("README.md"), 1)
        # E mantém a fonte como github
        readme = next(r for r in resultado if r.caminho == "README.md")
        self.assertEqual(readme.fonte, "github")

    def test_indisponibilidade_sem_erro_visivel_ao_consumidor(self):
        """Teste de contrato: motor de conhecimento indisponível não produz erro."""
        req = ContextoRequest(
            identidade="user1", escopo=["repo1"],
            consulta="status", repositorio="repo1", modo="lexical",
        )
        # conn=None simula KE indisponível, optin=True mas fallback silencioso
        resultado = integrar(_GITHUB_SAMPLE, req, conn=None, optin=True)
        # Apenas GitHub, sem exceção lançada
        self.assertEqual(len(resultado), len(_GITHUB_SAMPLE))
        self.assertTrue(all(r.fonte == "github" for r in resultado))


if __name__ == "__main__":
    unittest.main()
