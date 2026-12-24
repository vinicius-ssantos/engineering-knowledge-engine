# KE-M11 — estado de evidência

- #91: contrato integrado e change arquivada pela PR #128, base 31a2eecf88cee7c10a127081864a44fe1a1e43ee.
- #92: código v1 e testes reais PostgreSQL por trecho e revisão; smoke lexical/vetorial/híbrido real. Comparação representativa de baseline permanece pendente; não arquivar por smoke.
- #93: GO restrito à fronteira local; identidade do Gateway e consumidor externo BLOCKED, verificação na #95. Ver [evidência por critério](AUTORIZACAO-KE-M11.md). CI em JDK 25 aprovado; revisão automatizada independente pendente.
- #94: operação descartável JDK21, health, backup/restore com consulta real. Medição VRAM e falhas DB/Ollama em ambiente real ainda não qualificadas.
- #95: BLOCKED para integração compartilhada: sidecar Repo Research existente parado; nenhum adaptador KE ativo, e KE não autorizado na rota Gateway consultada. Não ampliar allowlist nem reiniciar serviço compartilhado para forçar PASS. Integração isolada e revisão do contrato podem avançar sem bypass.
- #96: NO_GO para adoção; resultados M5/M6 são históricos; falta holdout representativo com recall/p95 por estratégia e tarefa, consumidor real e verificador de evidência no SHA.

Piloto: benchmark/evidencia-ke-m11-operacao-local.json; 16 checks no SHA 71930842490b7105588bfc96b07e89d911218a96. Valores isolados não são p95. Testes unitários e integração simulada não substituem o consumidor. O verificador Java retorna NO_GO até evidência nova qualificada, sem gate humano obrigatório.

As duas changes restantes continuam abertas. Merge incremental da implementação não encerra seus requisitos nem autoriza produção.
