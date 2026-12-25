# Consultas na VPS: busca lexical com frases (25/12/2026)

Implantação na VPS, commit `b745991`, 361 trechos (o próprio KE), cinco primeiros resultados. Doze perguntas com o arquivo correto fixado antes da execução: sete sobre código, cinco sobre documentos. Roteiro temporário, não versionado; a amostra é pequena, escrita pelo próprio agente, e não é holdout.

| Modo | Código: acertos (em 1º) | Documentos: acertos (em 1º) |
|---|---|---|
| Lexical atual | 0/7 (0) | 3/5 (3) |
| Vetorial | 4/7 (3) | 5/5 (3) |
| Híbrido atual | 4/7 (3) | 5/5 (4) |
| Híbrido simulado com lexical "qualquer termo" | 4/7 (2) | 5/5 (3) |

A lexical usa `plainto_tsquery`, que exige todos os termos no mesmo trecho; por isso quase não devolve nada para frases, e o híbrido se apoia na vetorial. Trocar para "qualquer termo" melhora a lexical isolada (3/7 e 4/5), mas não o híbrido. **Decisão: não alterar a recuperação.**

Lacuna que continua em todos os modos: perguntas sobre limites de indexação e tamanho máximo de arquivo não trazem `IngestaoSnapshotKe.java` nem, para a segunda, `LeitorGitKe.java`. Reavaliar com perguntas de uso real antes de mexer em trechos ou ranking. A adoção continua ADIAR.

Para buscar um identificador no modo lexical, use um termo só ou poucos que apareçam juntos.
