import collections
import importlib.util
import pathlib
import unittest

path = pathlib.Path(__file__).resolve().parents[1] / "scripts" / "baseline_lexical.py"
spec = importlib.util.spec_from_file_location("baseline", path)
b = importlib.util.module_from_spec(spec)
spec.loader.exec_module(b)

class BaselineTest(unittest.TestCase):
    def test_normalizacao(self):
        self.assertEqual(b.tokens("Autorização OAuth"), ["autorizacao", "oauth"])

    def test_ranking(self):
        docs = {("a","doc"):collections.Counter({"oauth":3,"autorizacao":1}),
                ("b","doc"):collections.Counter({"build":2})}
        df = collections.Counter(term for doc in docs.values() for term in doc)
        self.assertEqual(b.rank("OAuth",docs,df,3), [("a","doc")])
        self.assertEqual(b.rank("inexistente",docs,df,3), [])

    def test_escopo_documental(self):
        self.assertTrue(b.PATTERN.fullmatch("docs/adr/0001-x.md"))
        self.assertTrue(b.PATTERN.fullmatch("openspec/specs/abc/spec.md"))
        for path in [".env","docs/adr/archive/a.md","openspec/changes/archive/x/spec.md","src/x.java","docs/pt-BR/adr/0001-x.md"]:
            self.assertIsNone(b.PATTERN.fullmatch(path))
