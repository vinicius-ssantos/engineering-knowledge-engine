"""Testes offline para deve_excluir() e esta_expirado() do ingerir_m6_optin."""
import datetime
import importlib.util
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
_spec = importlib.util.spec_from_file_location(
    "ingerir_m6_optin", ROOT / "scripts" / "ingerir_m6_optin.py"
)
_mod = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(_mod)
deve_excluir = _mod.deve_excluir
esta_expirado = _mod.esta_expirado
TTL_PADRAO = _mod.TTL_PADRAO
TIPOS_VALIDOS = _mod.TIPOS_VALIDOS


class TestDeveExcluir(unittest.TestCase):

    def test_arquivo_java_nao_excluido(self):
        self.assertFalse(deve_excluir("src/main/java/br/com/example/Foo.java"))

    def test_arquivo_md_nao_excluido(self):
        self.assertFalse(deve_excluir("docs/README.md"))

    def test_classe_compilada_excluida(self):
        self.assertTrue(deve_excluir("target/classes/br/com/example/Foo.class"))

    def test_jar_excluido(self):
        self.assertTrue(deve_excluir("libs/dependency.jar"))

    def test_binario_dll_excluido(self):
        self.assertTrue(deve_excluir("native/lib.dll"))

    def test_binario_so_excluido(self):
        self.assertTrue(deve_excluir("libs/native.so"))

    def test_imagem_png_excluida(self):
        self.assertTrue(deve_excluir("docs/screenshot.png"))

    def test_diretorio_target_excluido(self):
        self.assertTrue(deve_excluir("target/generated-sources/Foo.java"))

    def test_diretorio_node_modules_excluido(self):
        self.assertTrue(deve_excluir("frontend/node_modules/react/index.js"))

    def test_diretorio_pycache_excluido(self):
        self.assertTrue(deve_excluir("scripts/__pycache__/ingerir_m1.cpython-313.pyc"))

    def test_arquivo_pyc_excluido(self):
        self.assertTrue(deve_excluir("scripts/ingerir_m1.pyc"))

    def test_lock_file_excluido(self):
        self.assertTrue(deve_excluir("yarn.lock"))

    def test_arquivo_python_nao_excluido(self):
        self.assertFalse(deve_excluir("scripts/ingerir_m1.py"))

    def test_arquivo_no_build_excluido(self):
        self.assertTrue(deve_excluir("build/libs/app.jar"))


class TestEstaExpirado(unittest.TestCase):

    def test_none_sempre_expirado(self):
        self.assertTrue(esta_expirado(None, "codigo"))

    def test_agora_nao_expirado(self):
        agora = datetime.datetime.now(tz=datetime.timezone.utc)
        self.assertFalse(esta_expirado(agora, "codigo"))

    def test_expirado_codigo_24h(self):
        antigo = datetime.datetime.now(tz=datetime.timezone.utc) - datetime.timedelta(hours=25)
        self.assertTrue(esta_expirado(antigo, "codigo"))

    def test_expirado_issues_12h(self):
        antigo = datetime.datetime.now(tz=datetime.timezone.utc) - datetime.timedelta(hours=13)
        self.assertTrue(esta_expirado(antigo, "issues"))

    def test_nao_expirado_issues_8h(self):
        recente = datetime.datetime.now(tz=datetime.timezone.utc) - datetime.timedelta(hours=8)
        self.assertFalse(esta_expirado(recente, "issues"))

    def test_expirado_prs_6h(self):
        antigo = datetime.datetime.now(tz=datetime.timezone.utc) - datetime.timedelta(hours=7)
        self.assertTrue(esta_expirado(antigo, "pull_requests"))


class TestTiposValidos(unittest.TestCase):

    def test_tipos_definidos(self):
        self.assertIn("codigo", TIPOS_VALIDOS)
        self.assertIn("issues", TIPOS_VALIDOS)
        self.assertIn("pull_requests", TIPOS_VALIDOS)

    def test_ttl_maximo_24h(self):
        for tipo, ttl in TTL_PADRAO.items():
            self.assertLessEqual(ttl, 24, f"TTL de {tipo} excede 24h: {ttl}h")


if __name__ == "__main__":
    unittest.main()
