import pathlib
import sys
import unittest
from unittest.mock import patch

sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]/"scripts"))
import qualificar_m0 as q

class QualificarM0Test(unittest.TestCase):
    def test_ci_verde_nao_promove_m0(self):
        r=q.evaluate(q.BENCH,{k:0 for k in q.VALIDATORS},"a"*40,True)
        self.assertEqual(r["decision"],"NO_GO")
        self.assertEqual(r["checks"]["integridade_artefatos"],"PASS")
        self.assertIn("revisao_semantica_independente",r["blockers"])
        self.assertIn("recursos_e_ci",r["blockers"])

    def test_validador_ausente_ou_falho(self):
        for checks in ({}, {k:1 for k in q.VALIDATORS}):
            r=q.evaluate(q.BENCH,checks,"a"*40,True)
            self.assertEqual(r["checks"]["integridade_artefatos"],"FAIL")
            self.assertEqual(r["decision"],"NO_GO")

    def test_workspace_sujo(self):
        r=q.evaluate(q.BENCH,{k:0 for k in q.VALIDATORS},"a"*40,False)
        self.assertIn("workspace_nao_limpo",r["blockers"])

    def test_fonte_ausente_falha(self):
        import tempfile
        with tempfile.TemporaryDirectory() as tmp:
            with self.assertRaises(FileNotFoundError):
                q.evaluate(pathlib.Path(tmp),{},"a"*40,True)

    def test_baseline_remoto_nao_e_pass(self):
        r=q.evaluate(q.BENCH,{k:0 for k in q.VALIDATORS},"a"*40,True)
        self.assertEqual(r["checks"]["baseline_remoto"],"BLOCKED_DOCUMENTADO")
