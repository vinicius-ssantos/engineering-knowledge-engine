import pathlib
import sys
import unittest
import copy
sys.path.insert(0,str(pathlib.Path(__file__).resolve().parents[1]/"scripts"))
import preparar_revisao as p

class PacoteRevisaoTest(unittest.TestCase):
    def setUp(self):
        self.manifest={"repo":"a"*40}
        self.docs={("repo","docs/adr/0001-x.md"):b"Status: Proposed\nUma regra hipotetica.\n"}
        self.cases=[{"id":f"H{i:02}","repo":"repo","path":"docs/adr/0001-x.md",
                     "start":2,"end":2,"query":f"Consulta {i}","language":"pt-BR"} for i in range(50)]
        self.frozen={"snapshots":self.manifest,"references":[{"id":c["id"],"commit":"a"*40,
                      "span_sha256":p.sha(b"Uma regra hipotetica.")} for c in self.cases]}
    def test_pacote_sem_rankings(self):
        rows=p.montar(self.cases,self.frozen,self.manifest,self.docs)
        self.assertEqual(len(rows),50)
        self.assertEqual(set(rows[0]),{"id","query","language","source","excerpt"})
        self.assertEqual(rows[0]["excerpt"],"Uma regra hipotetica.")
    def test_hash_incorreto_recusa(self):
        self.frozen["references"][0]["span_sha256"]="0"*64
        with self.assertRaises(ValueError):p.montar(self.cases,self.frozen,self.manifest,self.docs)
    def test_intervalo_invalido_recusa(self):
        self.cases[0]["end"]=9
        with self.assertRaises(ValueError):p.montar(self.cases,self.frozen,self.manifest,self.docs)
    def test_duplicacao_recusa(self):
        self.cases[1]["id"]=self.cases[0]["id"]
        with self.assertRaises(ValueError):p.montar(self.cases,self.frozen,self.manifest,self.docs)
    def test_snapshot_divergente_recusa(self):
        with self.assertRaises(ValueError):p.montar(self.cases,self.frozen,{"repo":"b"*40},self.docs)
