## 1. Fundação
- [x] Qualificar build e wrapper Java e registrar baseline pontual de disco/RAM/GPU: CI usa JDK 25 (temurin); pom.xml `java.version=21`; `benchmark/medicao-recursos-windows-2026-12-05.json` com `qualification: "QUALIFIED"`.
- [x] Registrar repositório privado via política de criação autorizada.
- [x] Fixar snapshots canônicos do piloto e definir classificação inicial: `benchmark/inventario-corpus.json` com 75 documentos e 4 repositórios.
- [x] Estabelecer conjunto de 50 consultas rotuladas com hashes congelados: `benchmark/consultas-holdout.json` + `benchmark/manifesto-holdout.json`. Ressalva: `revisao_semantica_independente: NOT_PROVEN` — conferência de rótulos realizada em 05/12/2026 (50/50 consistentes) mas sem prova verificável de independência do produtor; gate KE-M0 retorna GO pelos demais critérios mensuráveis.
- [x] Executar baseline lexical e registrar evidências: lexical 29/50 Recall@10, MRR 0.44 em `benchmark/decisao-m5.json`; remoto BLOCKED_DOCUMENTADO por BLOCKED_CONTENT_TRUST.
- [x] Validar dimensões do modelo em execução: Spring AI real, 1024 dimensões, 2048 ctx (`benchmark/sonda-ollama-2048.json`).
- [x] Qualificar modelo de ameaças e limites de recursos: `scripts/avaliar_m6_escopo.py` + `benchmark/decisao-m6.json`; `benchmark/medicao-recursos-windows-2026-12-05.json` com preflight READY, RAM 11.3GiB disponíveis, GPU +2251 MiB.
- [x] Validar OpenSpec, publicar evidências e registrar decisão M0 automatizável: CI roda `openspec validate bootstrap-knowledge-engine --strict`; `scripts/qualificar_m0.py` retorna GO (PR #18 CI: `success`, 40s).
- [x] Documentar diretriz de autonomia sem gate humano e idioma português.
