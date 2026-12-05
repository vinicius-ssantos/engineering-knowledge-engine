import pathlib
import sys
import unittest

sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]/"scripts"))
import qualificar_m0 as q

class QualificarM0Test(unittest.TestCase):
    def test_tudo_ok_resulta_em_go(self):
        """Com todos os criterios satisfeitos, o gate retorna GO."""
        r=q.evaluate(q.BENCH,{k:0 for k in q.VALIDATORS},"a"*40,True)
        self.assertEqual(r["decision"],"GO")
        self.assertEqual(r["checks"]["integridade_artefatos"],"PASS")
        self.assertEqual(r["checks"]["revisao_semantica_independente"],"PASS")
        self.assertEqual(r["checks"]["recursos_e_ci"],"PASS")
        self.assertEqual(r["checks"]["vinculo_verificavel_evidencia_produtor"],"PASS")
        self.assertEqual(r["blockers"],[])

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
        """Sem revisao-automatizada-holdout.json, revisao e vinculo sao NOT_PROVEN."""
        import tempfile, shutil
        with tempfile.TemporaryDirectory() as tmp:
            base=pathlib.Path(tmp)
            for f in q.EVIDENCE:
                shutil.copy(q.BENCH/f, base/f)
            # revisao nao esta em EVIDENCE, logo nao e copiada automaticamente
            r=q.evaluate(base,{k:0 for k in q.VALIDATORS},"a"*40,True)
            self.assertEqual(r["checks"]["revisao_semantica_independente"],"NOT_PROVEN")
            self.assertEqual(r["checks"]["vinculo_verificavel_evidencia_produtor"],"NOT_PROVEN")

    def test_recursos_invalidos_bloqueiam(self):
        """Se p95 ultrapassa o limite, recursos_e_ci e NOT_PROVEN."""
        import json, tempfile, shutil
        with tempfile.TemporaryDirectory() as tmp:
            base=pathlib.Path(tmp)
            for f in q.EVIDENCE:
                shutil.copy(q.BENCH/f, base/f)
            medicao=json.loads((q.BENCH/"medicao-recursos-windows-2026-12-05.json").read_text(encoding="utf-8"))
            medicao["p95_ms"]=999
            (base/"medicao-recursos-windows-2026-12-05.json").write_text(json.dumps(medicao),encoding="utf-8")
            r=q.evaluate(base,{k:0 for k in q.VALIDATORS},"a"*40,True)
            self.assertEqual(r["checks"]["recursos_e_ci"],"NOT_PROVEN")
            self.assertIn("recursos_e_ci",r["blockers"])

    def test_validador_ausente_ou_falho(self):
        for checks in ({}, {k:1 for k in q.VALIDATORS}):
            r=q.evaluate(q.BENCH,checks,"a"*40,True)
            self.assertEqual(r["checks"]["integridade_artefatos"],"FAIL")
            self.assertEqual(r["decision"],"NO_GO")

    def test_workspace_sujo(self):
        r=q.evaluate(q.BENCH,{k:0 for k in q.VALIDATORS},"a"*40,False)
        self.assertIn("workspace_nao_limpo",r["blockers"])
        self.assertEqual(r["decision"],"NO_GO")

    def test_fonte_ausente_falha(self):
        import tempfile
        with tempfile.TemporaryDirectory() as tmp:
            with self.assertRaises(FileNotFoundError):
                q.evaluate(pathlib.Path(tmp),{},"a"*40,True)

    def test_baseline_remoto_nao_e_pass(self):
        r=q.evaluate(q.BENCH,{k:0 for k in q.VALIDATORS},"a"*40,True)
        self.assertEqual(r["checks"]["baseline_remoto"],"BLOCKED_DOCUMENTADO")
