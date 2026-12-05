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
        self.assertEqual(r["checks"]["revisao_semantica_independente"],"PASS")
        self.assertIn("recursos_e_ci",r["blockers"])

    def test_revisao_automatizada_com_incorreto_reprova(self):
        import json, tempfile, shutil
        with tempfile.TemporaryDirectory() as tmp:
            base=pathlib.Path(tmp)
            for f in q.EVIDENCE:
                shutil.copy(q.BENCH/f, base/f)
            dados=json.loads((q.BENCH/"revisao-automatizada-holdout.json").read_text(encoding="utf-8"))
            dados["vereditos"]["H01"]="INCORRETO"
            (base/"revisao-automatizada-holdout.json").write_text(json.dumps(dados),encoding="utf-8")
            r=q.evaluate(base,{k:0 for k in q.VALIDATORS},"a"*40,True)
            self.assertEqual(r["checks"]["revisao_semantica_independente"],"NOT_PROVEN")

    def test_revisao_automatizada_ausente_reprova(self):
        import tempfile, shutil
        with tempfile.TemporaryDirectory() as tmp:
            base=pathlib.Path(tmp)
            for f in q.EVIDENCE:
                shutil.copy(q.BENCH/f, base/f)
            r=q.evaluate(base,{k:0 for k in q.VALIDATORS},"a"*40,True)
            self.assertEqual(r["checks"]["revisao_semantica_independente"],"NOT_PROVEN")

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
