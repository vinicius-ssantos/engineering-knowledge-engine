import importlib.util
import pathlib
import sys
import unittest
from unittest.mock import patch

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1] / "scripts"))
import benchmark_vetorial_dev as v

class BenchmarkVetorialTest(unittest.TestCase):
    def test_fragmentacao_preserva_conteudo(self):
        text = "Linha de documentação.\n" * 250
        parts = v.chunks(text)
        self.assertEqual("".join(parts), text)
        self.assertTrue(all(len(p) <= v.MAX_CHARS for p in parts))

    def test_linha_longa_tem_limite(self):
        text = "a" * 4000
        self.assertEqual("".join(v.chunks(text)), text)
        self.assertTrue(all(len(p) <= v.MAX_CHARS for p in v.chunks(text)))

    def test_rrf_deterministico(self):
        a,b,c = ("a","1"),("b","2"),("c","3")
        self.assertEqual(v.rrf([a,b],[b,c,a]), [b,a,c])
        self.assertEqual(v.rrf([], [a,b]), [a,b])

    def test_metricas(self):
        self.assertEqual(v.metrics([{"x":1},{"x":None},{"x":11},{"x":2}],"x"),
                         {"hits_at_10":2,"mrr":0.3977})

    def test_lote_fora_do_limite_nao_chama_api(self):
        with patch.object(v,"api") as api:
            with self.assertRaises(ValueError):
                v.embed(["x"]*5)
            with self.assertRaises(ValueError):
                v.embed(["a"*(v.MAX_CHARS+1)])
            api.assert_not_called()

    def test_embedding_dimensao_invalida(self):
        with patch.object(v,"guard"), patch.object(v,"api",return_value={"embeddings":[[1.0]]}):
            with self.assertRaises(RuntimeError):
                v.embed(["texto"])
