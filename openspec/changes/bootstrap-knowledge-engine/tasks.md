## 1. Fundação
- [x] Qualificar build e wrapper Java 25 e registrar baseline pontual de disco/RAM/GPU.
- [x] Registrar repositório privado via política de criação autorizada.
- [x] Fixar snapshots canônicos do piloto e definir classificação inicial.
- [ ] Estabelecer conjunto independente de 50 consultas rotuladas (50 consultas com linhas e hashes congeladas). Conferência de rótulos contra snapshots pinados realizada em 05/12/2026 (50/50 consistentes, ver `docs/REVISAO-SEMANTICA-HOLDOUT.md`), mas sem prova verificável de independência do produtor: `revisao_semantica_independente` segue NOT_PROVEN em `scripts/qualificar_m0.py`.
- [ ] Executar baseline lexical e registrar evidências completas (local preliminar reproduzido e comparado com vetorial/RRF; remoto BLOCKED por content_trust; limitação documentada).
- [x] Validar dimensões do modelo em execução (Spring AI real, 1.024 dimensões, 3/3 testes).
- [ ] Qualificar modelo de ameaças e limites de recursos (inventário e testes negativos preliminares aprovados; medição interrompida pelo limite de RAM).
- [ ] Validar OpenSpec, publicar evidências e registrar decisão M0 automatizável.
- [x] Documentar diretriz de autonomia sem gate humano e idioma português.
