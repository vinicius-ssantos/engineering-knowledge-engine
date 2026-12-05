"""Testes KE-M5: decisão GO/NO_GO determinística a partir das métricas do holdout."""
import json
import pathlib
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

from qualificar_m5 import (
    METAS,
    avaliar_estrategia,
    calcular_recall_at_10,
    qualificar,
    verificar_referencias,
)

# Resultado sintético para testes
_RESULTADO_SINTETICO = {
    "status": "teste-sintetico",
    "query_sha256": "abc123",
    "queries": 50,
    "query_p95_ms": 263.0,
    "snapshots": {"repo1": "aaa"},
    "metrics": {
        "lexical":  {"hits_at_10": 29, "mrr": 0.4393},
        "vetorial": {"hits_at_10": 46, "mrr": 0.6348},
        "hibrido":  {"hits_at_10": 37, "mrr": 0.5068},
    },
    "results": [{"id": f"H{i:02d}"} for i in range(1, 51)],
}

_MANIFESTO_SINTETICO = {
    "references": [{"id": f"H{i:02d}", "span_sha256": "x"} for i in range(1, 51)],
}


class M5BenchmarkTest(unittest.TestCase):
    """Testes unitários — sem banco nem Ollama."""

    def test_recall_at_10_calcula_correto(self):
        """Recall@10 é calculado como hits / n_queries."""
        self.assertAlmostEqual(calcular_recall_at_10(46, 50), 0.92)
        self.assertAlmostEqual(calcular_recall_at_10(29, 50), 0.58)
        self.assertAlmostEqual(calcular_recall_at_10(0, 50), 0.0)

    def test_recall_zero_consultas_retorna_zero(self):
        """Com 0 consultas não divide por zero."""
        self.assertEqual(calcular_recall_at_10(0, 0), 0.0)

    def test_go_quando_recall_meta_atingida_e_p95_ok(self):
        """Estratégia com recall >= 85% e p95 <= 2s recebe GO."""
        d = avaliar_estrategia("vetorial", hits=46, mrr=0.63, n_queries=50, p95_ms=263.0)
        self.assertEqual(d["decisao"], "GO")
        self.assertTrue(d["recall_meta_atingida"])
        self.assertTrue(d["p95_meta_atingida"])

    def test_no_go_quando_recall_abaixo_meta(self):
        """Estratégia com recall < 85% recebe NO_GO."""
        d = avaliar_estrategia("lexical", hits=29, mrr=0.44, n_queries=50, p95_ms=263.0)
        self.assertEqual(d["decisao"], "NO_GO")
        self.assertFalse(d["recall_meta_atingida"])

    def test_no_go_quando_p95_acima_do_limite(self):
        """Estratégia com recall ok mas p95 > 2000ms recebe NO_GO."""
        d = avaliar_estrategia("vetorial", hits=46, mrr=0.63, n_queries=50, p95_ms=2500.0)
        self.assertEqual(d["decisao"], "NO_GO")
        self.assertFalse(d["p95_meta_atingida"])
        self.assertTrue(d["recall_meta_atingida"])

    def test_decisao_global_go_quando_alguma_estrategia_passa(self):
        """Decisão global é GO se ao menos uma estratégia local atingiu os critérios."""
        dec = qualificar(_RESULTADO_SINTETICO, _MANIFESTO_SINTETICO)
        self.assertEqual(dec["decisao"], "GO")

    def test_estrategia_recomendada_e_a_melhor_go(self):
        """Estratégia recomendada é a que atingiu GO com maior recall."""
        dec = qualificar(_RESULTADO_SINTETICO, _MANIFESTO_SINTETICO)
        # Vetorial é a única com GO (46/50=92%), lexical e hibrido ficam abaixo
        self.assertEqual(dec["estrategia_recomendada"], "vetorial")

    def test_mcp_remoto_e_not_comparable(self):
        """MCP remoto sempre NOT_COMPARABLE neste holdout."""
        dec = qualificar(_RESULTADO_SINTETICO, _MANIFESTO_SINTETICO)
        self.assertEqual(dec["estrategias"]["mcp_remoto"]["decisao"], "NOT_COMPARABLE")
        self.assertIn("BLOCKED_CONTENT_TRUST", dec["estrategias"]["mcp_remoto"]["motivo"])

    def test_no_go_global_quando_nenhuma_estrategia_passa(self):
        """Decisão global é NO_GO se nenhuma estratégia local atingiu as metas."""
        resultado_fraco = {
            **_RESULTADO_SINTETICO,
            "metrics": {
                "lexical":  {"hits_at_10": 20, "mrr": 0.30},
                "vetorial": {"hits_at_10": 30, "mrr": 0.40},
                "hibrido":  {"hits_at_10": 25, "mrr": 0.35},
            },
        }
        dec = qualificar(resultado_fraco, _MANIFESTO_SINTETICO)
        self.assertEqual(dec["decisao"], "NO_GO")

    def test_sem_estrategia_go_recomenda_melhor_recall(self):
        """Com NO_GO global, recomenda a estratégia de maior recall."""
        resultado_fraco = {
            **_RESULTADO_SINTETICO,
            "metrics": {
                "lexical":  {"hits_at_10": 20, "mrr": 0.30},
                "vetorial": {"hits_at_10": 30, "mrr": 0.40},  # maior recall
                "hibrido":  {"hits_at_10": 25, "mrr": 0.35},
            },
        }
        dec = qualificar(resultado_fraco, _MANIFESTO_SINTETICO)
        self.assertEqual(dec["estrategia_recomendada"], "vetorial")

    def test_referencias_completas_quando_todas_presentes(self):
        """Verificação de referências passa quando 100% dos IDs estão no manifesto."""
        ref = verificar_referencias(_MANIFESTO_SINTETICO, _RESULTADO_SINTETICO)
        self.assertTrue(ref["referencias_completas"])
        self.assertEqual(ref["ids_sem_referencia"], [])

    def test_referencias_incompletas_detectadas(self):
        """IDs sem referência são detectados."""
        manifesto_incompleto = {
            "references": [{"id": "H01", "span_sha256": "x"}]  # só H01
        }
        ref = verificar_referencias(manifesto_incompleto, _RESULTADO_SINTETICO)
        self.assertFalse(ref["referencias_completas"])
        self.assertIn("H02", ref["ids_sem_referencia"])

    def test_no_go_quando_referencias_incompletas(self):
        """Decisão global é NO_GO se referências não estão 100% presentes."""
        manifesto_incompleto = {
            "references": [{"id": "H01", "span_sha256": "x"}]
        }
        dec = qualificar(_RESULTADO_SINTETICO, manifesto_incompleto)
        self.assertEqual(dec["decisao"], "NO_GO")

    def test_decisao_reprodutivel_mesmos_dados_mesmo_resultado(self):
        """Decisão é determinística: mesmos dados sempre produzem mesmo resultado."""
        dec1 = qualificar(_RESULTADO_SINTETICO, _MANIFESTO_SINTETICO)
        dec2 = qualificar(_RESULTADO_SINTETICO, _MANIFESTO_SINTETICO)
        self.assertEqual(json.dumps(dec1, sort_keys=True), json.dumps(dec2, sort_keys=True))

    def test_metas_refletem_benchmark_md(self):
        """Metas definidas correspondem ao protocolo em BENCHMARK.md."""
        self.assertEqual(METAS["recall_at_10_min"], 0.85)
        self.assertEqual(METAS["p95_quente_ms_max"], 2000)


class M5HoldoutRealTest(unittest.TestCase):
    """Testes contra o holdout real do projeto."""

    @classmethod
    def setUpClass(cls):
        resultado_path = ROOT / "benchmark" / "resultado-holdout.json"
        manifesto_path = ROOT / "benchmark" / "manifesto-holdout.json"
        if not resultado_path.exists() or not manifesto_path.exists():
            raise unittest.SkipTest("Arquivos de holdout não encontrados")
        cls.resultado = json.loads(resultado_path.read_text(encoding="utf-8"))
        cls.manifesto = json.loads(manifesto_path.read_text(encoding="utf-8"))
        cls.decisao = qualificar(cls.resultado, cls.manifesto)

    def test_holdout_real_tem_50_queries(self):
        """Holdout real tem 50 consultas."""
        self.assertEqual(self.resultado["queries"], 50)

    def test_holdout_real_vetorial_atinge_meta(self):
        """Vetorial no holdout real atinge Recall@10 >= 85%."""
        d = self.decisao["estrategias"]["vetorial"]
        self.assertGreaterEqual(d["recall_at_10"], 0.85, "Vetorial abaixo da meta de 85%")
        self.assertEqual(d["decisao"], "GO")

    def test_holdout_real_p95_abaixo_do_limite(self):
        """p95 do holdout real está abaixo de 2s."""
        p95 = self.resultado.get("query_p95_ms", 0)
        self.assertLessEqual(p95, METAS["p95_quente_ms_max"],
                             f"p95 {p95}ms excede 2000ms")

    def test_holdout_real_referencias_completas(self):
        """100% das queries têm referência verificável no manifesto."""
        self.assertTrue(self.decisao["referencias"]["referencias_completas"])

    def test_holdout_real_decisao_e_go(self):
        """Decisão global no holdout real é GO."""
        self.assertEqual(self.decisao["decisao"], "GO")

    def test_holdout_real_estrategia_recomendada_e_vetorial(self):
        """Estratégia recomendada é vetorial (melhor recall com GO)."""
        self.assertEqual(self.decisao["estrategia_recomendada"], "vetorial")


if __name__ == "__main__":
    unittest.main()
