# Decisão de prontidão KE-M0 — NO-GO

Base da análise: main b82f8cb0aecde2013aaf886135af50668f8492c4. Data: 02/12/2026.

## Gate executável
Executar `py -3 scripts/qualificar_m0.py` (ou `python` no Linux). O relatório contém revisão Git observada, estado do workspace, SHA-256 dos artefatos, checks e bloqueios. A validação normal retorna 0 somente quando a integridade dos artefatos e as verificações implementadas passam; isso não significa GO. O modo `--require-go` retorna 2 enquanto a promoção estiver bloqueada, ou 1 para erro de integridade/execução. A saída é um relatório de prontidão, não uma attestation assinada. O CI valida o relatório, sem exigir GO de um PR de pesquisa.

## Evidências atuais
- Build Java e contrato Spring AI aprovados anteriormente; embedding real sintético registrado, 1.024 dimensões e contexto 2.048.
- Dois conjuntos de 50 consultas, resultados por arquivo e hashes. A segunda amostra não tem revisão independente.
- Corpus inventariado e scan aprovado; preflight negativo não equivale a API multi-tenant.
- Baseline MCP remoto bloqueado por content_trust; limitação registrada, não confundida com resultado de pesquisa.
- Medição de recursos interrompida pelo guard de RAM; consumo incremental e impacto CI não provados.

## Critérios ainda abertos
1. Revisão por agente distinto, com rótulos semânticos e casos multirrepositório; demonstrar identidade/procedência do produtor, não aceitar arquivo autodeclarado como revisão independente.
2. Medição reproduzível com pelo menos 8 GiB livres antes de iniciar, preservando o guard de 4 GiB livres durante execução. Comparar carga de CI equivalente e registrar orçamento incremental e impacto. Não forçar concorrência nem parar serviços.
3. Implementar a validação verificável dessas evidências, incluindo vínculo ao SHA e critérios de aceitação. Somente então habilitar caminho GO em código e qualificar seus testes positivos e negativos.

A promoção está explicitamente desabilitada nesta versão do gate. Não há aprovação humana substitutiva nem autorização para produção. KE-M0 permanece aberto; não arquivar OpenSpec nem iniciar M1 como etapa qualificada. A proteção remota da main continua não imposta pelo plano GitHub; CI e gate são convenções executáveis até autoridade Git qualificada.
