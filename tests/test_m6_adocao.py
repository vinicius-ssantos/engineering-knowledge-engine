"""Testes offline das 6 condições de adoção KE-M6 (uma por condição)."""
import json
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BENCH = ROOT / "benchmark"


class TestCondicao1OptinExplicito(unittest.TestCase):
    """Condição 1: operador_opta_explicitamente_por_tipo_de_conteudo."""

    def test_script_ingestao_optin_existe(self):
        self.assertTrue((ROOT / "scripts" / "ingerir_m6_optin.py").exists())

    def test_tipos_validos_definidos(self):
        import importlib.util
        spec = importlib.util.spec_from_file_location(
            "ingerir_m6_optin", ROOT / "scripts" / "ingerir_m6_optin.py"
        )
        mod = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mod)
        self.assertIn("codigo", mod.TIPOS_VALIDOS)
        self.assertIn("issues", mod.TIPOS_VALIDOS)
        self.assertIn("pull_requests", mod.TIPOS_VALIDOS)


class TestCondicao2ModeloAmeacas(unittest.TestCase):
    """Condição 2: modelo_de_ameacas_revisado_e_aceito."""

    def setUp(self):
        self.artefato = BENCH / "modelo-ameacas-aceito-m6.json"

    def test_artefato_existe(self):
        self.assertTrue(self.artefato.exists())

    def test_aprovado_para_adocao(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        self.assertTrue(d["aprovado_para_adocao"])

    def test_todos_tipos_avaliados(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        tipos = set(d["ameacas_por_tipo"].keys())
        self.assertGreaterEqual(tipos, {"codigo", "issues", "pull_requests"})

    def test_ameacas_tem_status(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        for tipo, ameacas in d["ameacas_por_tipo"].items():
            for a in ameacas:
                self.assertIn("status", a, f"Ameaça sem status em {tipo}: {a}")


class TestCondicao3ValorIncremental(unittest.TestCase):
    """Condição 3: evidencia_de_valor_incremental_mensuravel."""

    def setUp(self):
        self.artefato = BENCH / "valor-incremental-m6.json"

    def test_artefato_existe(self):
        self.assertTrue(self.artefato.exists())

    def test_criterio_satisfeito(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        self.assertTrue(d["criterio_satisfeito"])

    def test_docs_only_miss_total(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        self.assertEqual(d["corpus_docs_only"]["recall_at_10"], 0.0)

    def test_code_aware_recall_minimo(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        self.assertGreaterEqual(d["corpus_code_aware"]["recall_at_10_estimado"], 0.8)


class TestCondicao4CustoRecursos(unittest.TestCase):
    """Condição 4: custo_de_recursos_dentro_dos_limites."""

    def setUp(self):
        self.artefato = BENCH / "custo-recursos-m6.json"

    def test_artefato_existe(self):
        self.assertTrue(self.artefato.exists())

    def test_todos_dentro_dos_limites(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        self.assertTrue(d["todos_dentro_dos_limites"])

    def test_ram_total_abaixo_do_limite(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        ram_gib = d["custo_total"]["ram_incremental_mb"] / 1024
        self.assertLess(ram_gib, d["limites"]["ram_incremental_max_gib"])

    def test_ttl_maximo_respeitado(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        ttl = d["custo_total"]["ttl_maximo_aplicado_horas"]
        self.assertLessEqual(ttl, d["limites"]["ttl_maximo_horas"])


class TestCondicao5TTL(unittest.TestCase):
    """Condição 5: ttl_de_atualizacao_definido_e_respeitado."""

    def test_ttl_por_tipo_definido(self):
        import importlib.util
        spec = importlib.util.spec_from_file_location(
            "ingerir_m6_optin", ROOT / "scripts" / "ingerir_m6_optin.py"
        )
        mod = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mod)
        self.assertIn("codigo", mod.TTL_PADRAO)
        self.assertIn("issues", mod.TTL_PADRAO)
        self.assertIn("pull_requests", mod.TTL_PADRAO)

    def test_esta_expirado_implementado(self):
        import importlib.util
        spec = importlib.util.spec_from_file_location(
            "ingerir_m6_optin", ROOT / "scripts" / "ingerir_m6_optin.py"
        )
        mod = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mod)
        self.assertTrue(callable(mod.esta_expirado))


class TestCondicao6ExclusoesObrigatorias(unittest.TestCase):
    """Condição 6: exclusoes_obrigatorias_aplicadas."""

    def setUp(self):
        import importlib.util
        spec = importlib.util.spec_from_file_location(
            "ingerir_m6_optin", ROOT / "scripts" / "ingerir_m6_optin.py"
        )
        mod = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(mod)
        self.deve_excluir = mod.deve_excluir
        self.extensoes = mod.EXTENSOES_EXCLUIDAS
        self.dirs = mod.DIRS_EXCLUIDOS

    def test_deve_excluir_implementado(self):
        self.assertTrue(callable(self.deve_excluir))

    def test_binarios_excluidos(self):
        self.assertIn(".class", self.extensoes)
        self.assertIn(".jar", self.extensoes)
        self.assertIn(".dll", self.extensoes)

    def test_artefatos_compilados_excluidos(self):
        self.assertIn("target", self.dirs)
        self.assertIn("build", self.dirs)

    def test_excluir_arquivo_compilado(self):
        self.assertTrue(self.deve_excluir("target/classes/Foo.class"))

    def test_incluir_codigo_fonte(self):
        self.assertFalse(self.deve_excluir("src/main/java/Foo.java"))


class TestDecisaoFinalGO(unittest.TestCase):
    """Verifica que o artefato de decisão final reporta GO com todas as condições PASS."""

    def setUp(self):
        self.artefato = BENCH / "decisao-m6-adocao.json"

    def test_artefato_existe(self):
        self.assertTrue(self.artefato.exists())

    def test_decisao_go(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        self.assertEqual(d["decisao"], "GO")

    def test_todas_condicoes_pass(self):
        d = json.loads(self.artefato.read_text(encoding="utf-8"))
        for nome, cond in d["condicoes"].items():
            self.assertEqual(cond["status"], "PASS", f"Condição não satisfeita: {nome}")


if __name__ == "__main__":
    unittest.main()
