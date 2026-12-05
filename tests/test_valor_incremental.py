"""Testes para avaliar_valor_incremental.py."""
import json
import pathlib
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
BENCH = ROOT / "benchmark"

from avaliar_valor_incremental import avaliar, classificar_query, LIMITE


def _holdout(results):
    return {"results": results, "queries": len(results), "digest": "test"}


class ClassificarQueryTest(unittest.TestCase):
    def test_rank_dentro_do_limite_e_hit(self):
        c = classificar_query({"id": "H01", "lexical": LIMITE, "vetorial": 1})
        self.assertTrue(c["lexical_hit"])
        self.assertTrue(c["vetorial_hit"])

    def test_rank_acima_do_limite_e_miss(self):
        c = classificar_query({"id": "H01", "lexical": LIMITE + 1, "vetorial": LIMITE + 1})
        self.assertFalse(c["lexical_hit"])
        self.assertFalse(c["vetorial_hit"])

    def test_null_e_miss(self):
        c = classificar_query({"id": "H01", "lexical": None, "vetorial": None})
        self.assertFalse(c["lexical_hit"])
        self.assertFalse(c["vetorial_hit"])


class AvaliarValorIncrementalTest(unittest.TestCase):
    def test_quatros_categorias_mutuamente_exclusivas(self):
        r = avaliar(_holdout([
            {"id": "H01", "lexical": 1,    "vetorial": 1},    # ambos
            {"id": "H02", "lexical": None, "vetorial": 1},    # vetorial_only
            {"id": "H03", "lexical": 1,    "vetorial": None}, # lexical_only
            {"id": "H04", "lexical": None, "vetorial": None}, # nenhum
        ]))
        self.assertEqual(r["hits_ambos"],        1)
        self.assertEqual(r["hits_vetorial_only"], 1)
        self.assertEqual(r["hits_lexical_only"],  1)
        self.assertEqual(r["hits_nenhum"],        1)

    def test_somatorio_igual_ao_total(self):
        r = avaliar(_holdout([
            {"id": "H01", "lexical": 1, "vetorial": 1},
            {"id": "H02", "lexical": None, "vetorial": 2},
        ]))
        total = r["hits_ambos"] + r["hits_vetorial_only"] + r["hits_lexical_only"] + r["hits_nenhum"]
        self.assertEqual(total, r["n_queries"])

    def test_rank_exatamente_no_limite_e_hit(self):
        r = avaliar(_holdout([{"id": "H01", "lexical": LIMITE, "vetorial": LIMITE}]))
        self.assertEqual(r["lexical_hits_at_10"], 1)
        self.assertEqual(r["vetorial_hits_at_10"], 1)

    def test_rank_um_acima_do_limite_e_miss(self):
        r = avaliar(_holdout([{"id": "H01", "lexical": LIMITE + 1, "vetorial": LIMITE + 1}]))
        self.assertEqual(r["lexical_hits_at_10"], 0)
        self.assertEqual(r["vetorial_hits_at_10"], 0)

    def test_valor_incremental_absoluto_correto(self):
        # 2 vetorial_only → valor incremental = 2
        r = avaliar(_holdout([
            {"id": "H01", "lexical": None, "vetorial": 1},
            {"id": "H02", "lexical": None, "vetorial": 2},
            {"id": "H03", "lexical": 1,    "vetorial": 1},
        ]))
        self.assertEqual(r["valor_incremental_absoluto"], 2)

    def test_valor_incremental_pct_sobre_lexical(self):
        # lexical=2 hits, vetorial_only=2 → 100%
        r = avaliar(_holdout([
            {"id": "H01", "lexical": 1,    "vetorial": 1},
            {"id": "H02", "lexical": 1,    "vetorial": 1},
            {"id": "H03", "lexical": None, "vetorial": 1},
            {"id": "H04", "lexical": None, "vetorial": 1},
        ]))
        self.assertEqual(r["valor_incremental_pct_sobre_lexical"], 100.0)

    def test_recuperacao_de_misses_lexical(self):
        # 3 misses lexicais, 2 recuperados pelo vetorial → 66.7%
        r = avaliar(_holdout([
            {"id": "H01", "lexical": None, "vetorial": 1},
            {"id": "H02", "lexical": None, "vetorial": 2},
            {"id": "H03", "lexical": None, "vetorial": None},
        ]))
        self.assertAlmostEqual(r["recuperacao_de_misses_lexical_pct"], 66.7, places=0)

    def test_sem_misses_recuperacao_e_100(self):
        r = avaliar(_holdout([{"id": "H01", "lexical": 1, "vetorial": 1}]))
        # misses_lex = 0 → retorna 100.0
        self.assertEqual(r["recuperacao_de_misses_lexical_pct"], 100.0)


class HoldoutRealTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        path = BENCH / "resultado-holdout.json"
        if not path.exists():
            raise unittest.SkipTest("resultado-holdout.json nao encontrado")
        cls.resultado = avaliar(json.loads(path.read_text(encoding="utf-8")))

    def test_vetorial_supera_lexical(self):
        self.assertGreater(self.resultado["vetorial_hits_at_10"], self.resultado["lexical_hits_at_10"])

    def test_valor_incremental_positivo(self):
        self.assertGreater(self.resultado["hits_vetorial_only"], 0)

    def test_recuperacao_de_misses_acima_de_80_pct(self):
        self.assertGreater(self.resultado["recuperacao_de_misses_lexical_pct"], 80.0)

    def test_somatorio_fecha_em_50(self):
        r = self.resultado
        total = r["hits_ambos"] + r["hits_vetorial_only"] + r["hits_lexical_only"] + r["hits_nenhum"]
        self.assertEqual(total, 50)
