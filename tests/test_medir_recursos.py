import pathlib
import sys
import unittest
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]/"scripts"))
import medir_recursos as m

class MedirRecursosTest(unittest.TestCase):
    def setUp(self):
        self.base=[{"available_ram_bytes":8*m.GIB} for _ in range(5)]
        self.state={"online":True,"idle":True,"model_match":True}
    def test_limites_inclusivos(self):
        self.assertEqual(m.blockers(self.base,15*m.GIB,self.state),[])
    def test_amostra_abaixo_limite(self):
        self.base[2]["available_ram_bytes"]-=1
        self.assertIn("RAM_START_BELOW_8_GIB",m.blockers(self.base,15*m.GIB,self.state))
    def test_sem_amostras_bloqueia(self):
        self.assertIn("RAM_START_BELOW_8_GIB",m.blockers([],15*m.GIB,self.state))
    def test_disco_insuficiente(self):
        self.assertIn("DISK_BELOW_15_GIB",m.blockers(self.base,15*m.GIB-1,self.state))
    def test_ollama_indisponivel(self):
        self.state["online"]=False
        r=m.report_preflight(self.base,15*m.GIB,self.state)
        self.assertEqual(r["status"],"BLOCKED")
        self.assertFalse(r["benchmark_started"])
        self.assertEqual(r["qualification"],"NOT_PROVEN")
        self.assertIn("OLLAMA_UNAVAILABLE",r["blockers"])
    def test_modelo_ocupado(self):
        self.state["idle"]=False
        self.assertIn("OLLAMA_BUSY",m.blockers(self.base,15*m.GIB,self.state))
    def test_digest_incorreto(self):
        self.state["model_match"]=False
        self.assertIn("MODEL_DIGEST_MISMATCH",m.blockers(self.base,15*m.GIB,self.state))
    def test_preflight_pronto_nao_qualifica(self):
        r=m.report_preflight(self.base,15*m.GIB,self.state)
        self.assertEqual(r["status"],"READY")
        self.assertFalse(r["benchmark_started"])
        self.assertEqual(r["qualification"],"NOT_PROVEN")
