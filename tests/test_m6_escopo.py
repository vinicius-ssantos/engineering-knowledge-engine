"""Testes KE-M6: avaliação de escopo com adoção condicional, modelo de ameaças e custo."""
import json
import pathlib
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

from avaliar_m6_escopo import (
    CONDICOES_ADOCAO,
    CONTEUDOS_CANDIDATOS,
    EXCLUSOES_OBRIGATORIAS,
    MODELO_AMEACAS,
    REQUISITOS_CUSTO,
    avaliar_conteudo,
    avaliar_m6,
    calcular_custo_estimado,
    verificar_prereq_m5,
)

_M5_GO = {
    "decisao": "GO",
    "estrategia_recomendada": "vetorial",
    "estrategias": {
        "vetorial": {"recall_at_10": 0.92, "decisao": "GO"},
    },
}

_M5_NO_GO = {
    "decisao": "NO_GO",
    "estrategia_recomendada": "vetorial",
}


class M6EscopoTest(unittest.TestCase):
    """Testes unitários — sem banco nem Ollama."""

    def test_prereq_m5_satisfeita_quando_go(self):
        """M5 GO satisfaz o pré-requisito de M6."""
        p = verificar_prereq_m5(_M5_GO)
        self.assertTrue(p["satisfeita"])
        self.assertEqual(p["decisao_m5"], "GO")

    def test_prereq_m5_nao_satisfeita_quando_no_go(self):
        """M5 NO_GO bloqueia M6."""
        p = verificar_prereq_m5(_M5_NO_GO)
        self.assertFalse(p["satisfeita"])

    def test_m6_bloqueado_quando_m5_no_go(self):
        """M6 retorna BLOQUEADO quando M5 não está qualificado."""
        resultado = avaliar_m6(_M5_NO_GO)
        self.assertEqual(resultado["recomendacao"], "BLOQUEADO")
        self.assertIn("M5 não qualificado", resultado["motivo"])

    def test_m6_condicional_quando_m5_go(self):
        """M6 retorna CONDICIONAL (nunca GO automático) quando M5 está qualificado."""
        resultado = avaliar_m6(_M5_GO)
        self.assertEqual(resultado["recomendacao"], "CONDICIONAL")

    def test_m6_nunca_go_automatico(self):
        """M6 nunca retorna GO — adoção requer decisão explícita do operador."""
        resultado = avaliar_m6(_M5_GO)
        self.assertNotEqual(resultado["recomendacao"], "GO")

    def test_conteudos_candidatos_avaliados(self):
        """Todos os tipos de conteúdo candidatos são avaliados."""
        resultado = avaliar_m6(_M5_GO)
        for tipo in CONTEUDOS_CANDIDATOS:
            self.assertIn(tipo, resultado["conteudos_candidatos"])

    def test_exclusoes_obrigatorias_presentes(self):
        """Exclusões obrigatórias estão documentadas na avaliação."""
        resultado = avaliar_m6(_M5_GO)
        for exclusao in EXCLUSOES_OBRIGATORIAS:
            self.assertIn(exclusao, resultado["exclusoes_obrigatorias"])

    def test_modelo_ameacas_por_tipo(self):
        """Modelo de ameaças está definido para cada tipo de conteúdo."""
        resultado = avaliar_m6(_M5_GO)
        for tipo in CONTEUDOS_CANDIDATOS:
            self.assertIn(tipo, resultado["modelo_ameacas"])
            self.assertGreater(len(resultado["modelo_ameacas"][tipo]), 0)

    def test_condicoes_para_adocao_documentadas(self):
        """Condições para adoção condicional estão listadas."""
        resultado = avaliar_m6(_M5_GO)
        self.assertGreater(len(resultado["condicoes_para_adocao"]), 0)
        for cond in CONDICOES_ADOCAO:
            self.assertIn(cond, resultado["condicoes_para_adocao"])

    def test_custo_estimado_por_tipo(self):
        """Estimativa de custo está calculada para cada tipo."""
        resultado = avaliar_m6(_M5_GO)
        for tipo in CONTEUDOS_CANDIDATOS:
            self.assertIn(tipo, resultado["custo_estimado"])
            self.assertIn("ram_incremental_mb", resultado["custo_estimado"][tipo])

    def test_custo_estimado_dentro_dos_limites(self):
        """Custo estimado para 4 repos está dentro dos limites de RAM."""
        resultado = avaliar_m6(_M5_GO, n_repos=4)
        self.assertTrue(resultado["custo_dentro_dos_limites"])

    def test_custo_codigo_maior_que_issues(self):
        """Código tem mais chunks estimados do que issues (3x vs 1.5x multiplier)."""
        custo_codigo = calcular_custo_estimado(4, "codigo")
        custo_issues = calcular_custo_estimado(4, "issues")
        self.assertGreater(custo_codigo["chunks_estimados"], custo_issues["chunks_estimados"])

    def test_avaliar_conteudo_codigo_tem_ameacas(self):
        """Avaliação de código inclui ameaças de prompt injection e segredos."""
        c = avaliar_conteudo("codigo")
        self.assertIn("prompt_injection_via_comentarios", c["ameacas"])
        self.assertIn("segredos_em_codigo_fonte", c["ameacas"])

    def test_avaliar_conteudo_issues_tem_ameacas(self):
        """Avaliação de issues inclui ameaças de conteúdo não revisado."""
        c = avaliar_conteudo("issues")
        self.assertIn("conteudo_nao_revisado_de_terceiros", c["ameacas"])

    def test_nota_sem_adocao_automatica(self):
        """Nota sobre não adoção automática está presente no resultado."""
        resultado = avaliar_m6(_M5_GO)
        self.assertIn("opt-in explícito", resultado["nota"])

    def test_requisitos_custo_definidos(self):
        """Requisitos de custo e TTL estão definidos."""
        self.assertIn("ram_incremental_max_gib", REQUISITOS_CUSTO)
        self.assertIn("ttl_maximo_horas", REQUISITOS_CUSTO)
        self.assertIn("impacto_ci_max_pct", REQUISITOS_CUSTO)


class M6HoldoutRealTest(unittest.TestCase):
    """Testes contra o arquivo de decisão M5 real."""

    @classmethod
    def setUpClass(cls):
        decisao_m5_path = ROOT / "benchmark" / "decisao-m5.json"
        if not decisao_m5_path.exists():
            raise unittest.SkipTest("decisao-m5.json não encontrado")
        cls.decisao_m5 = json.loads(decisao_m5_path.read_text(encoding="utf-8"))
        cls.resultado_m6 = avaliar_m6(cls.decisao_m5)

    def test_m5_real_satisfaz_prereq_m6(self):
        """M5 real (GO) satisfaz pré-requisito de M6."""
        p = verificar_prereq_m5(self.decisao_m5)
        self.assertTrue(p["satisfeita"])

    def test_m6_real_e_condicional(self):
        """M6 avaliado sobre M5 real retorna CONDICIONAL."""
        self.assertEqual(self.resultado_m6["recomendacao"], "CONDICIONAL")

    def test_m6_real_tem_conteudos_avaliados(self):
        """M6 avaliado sobre M5 real tem todos os tipos de conteúdo."""
        for tipo in CONTEUDOS_CANDIDATOS:
            self.assertIn(tipo, self.resultado_m6["conteudos_candidatos"])


if __name__ == "__main__":
    unittest.main()
