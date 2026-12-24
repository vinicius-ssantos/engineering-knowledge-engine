# Design — M11: recuperação e autorização confiáveis

## Contexto
Corrigir chunk/ranking/SQL e implementar autorização, snapshot e egress; testes reais e negativos. Aplicar resultados pertinentes de R1 e fixtures R0, sem esperar pesquisa global.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[define-product-contract](../archive/2026-12-10-define-product-contract/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #92 — Entregar recuperação correta por trecho, revisão e ranking
Implementar correções qualificadas de #39/#61: identidade de chunk, consulta SQL válida, ranking explícito, desempate determinístico, retorno do trecho encontrado e score, seleção de revisão e configuração vetorial/lexical coerente. Usar melhor estratégia medida, não híbrido obrigatório.

Critérios: PostgreSQL/pgvector real em ambiente isolado; corpus com mesmo caminho em revisões distintas, match no meio do arquivo, empates e ausência de resultado; zero mistura de SHA, consultas válidas, score/ranking preservado; comparar baseline e rollback por perfil.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/92

### #93 — Entregar fronteira de autorização, snapshot e egress confiáveis
Implementar controles qualificados de #46/#66/#67/#74: identidade autenticada, autorização por repo/SHA, manifesto Git e geração imutável, rejeição de revogação, segredo e dados não autorizados; credenciais de menor privilégio e limites de entrada/saída. Não ampliar permissões nem substituir Gateway.

Critérios: Testes negativos de identidade forjada, path traversal, symlink, SHA divergente, corrida de revogação, cache, logs, prompt injection e limite serializado; zero vazamento nas fixtures; evidência de autenticação fim a fim e leitura de blobs exatos; fallback não contorna negação.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/93

## #92 — Ensaio de estabilidade sobre 0868138

Comparar o desempate por ID serial com a chave natural única dentro da geração. Manter rankings lexical e vetorial opostos e inverter a ordem de inserção. Exigir os mesmos trechos e scores RRF nas duas cargas. Rejeitar vetores inválidos antes da busca vetorial e manter a rota lexical sem modelo. Usar a imagem pgvector fixada no CI com banco descartável. Rollback por reversão do commit, sem migração de dados. A comparação de modelos e ANN permanece separada.

## #93 — Autorização da API v1 sobre 30f19fb

Exigir JSON inequívoco para política e requisição, sem alterar o leitor global do Spring. Exigir respostas sem cache e validar metadados antes da saída. Testar negação antes da busca, revogação durante a busca e descarte integral de resultados inconsistentes. Reverter o commit com o perfil contexto-api desativado em caso de regressão.

## #92 e #39 — Comparação por trecho pré-registrada em e91deb0

Rodar `scripts/ke-m11-pilot.ps1 -BenchmarkRanking` após build limpo JDK 21. Conferir hashes do inventário, manifesto, 75 blobs Git, 50 perguntas e 50 intervalos. Dois documentos sem rótulo têm linhas acima de 1.400 caracteres e ficam fora da ingestão v1. Preservar os 73 restantes, sem seleção por resultado. Uma geração nova por repositório em pgvector descartável e credencial de leitura por escopo. Não promover índice anterior.

Aquecer as três estratégias na primeira pergunta, depois alternar a primeira estratégia por consulta. Medir no HTTP local Hit@10 do caminho, Hit@10 e MRR@10 por interseção de linhas no caminho rotulado, p50/p95 por posto mais próximo e cardinalidade. Rank zero indica ausência. Verificar todos os trechos retornados contra o Git. Comparar por idioma e por presença de sigla em caixa alta, sublinhado, barra ou camelCase. Não chamar os acertos de recall exaustivo. A coleção histórica já foi observada, portanto é regressão, sem ajuste. A baseline de rollback é lexical sem inferência. Escolher candidato por mais interseções, depois maior MRR e menor p95, com alvo de 85% de acertos e 500 ms. Sem adoção automática. Manter análise de ANN, outros modelos e consumidor separada.

### Correção anterior à primeira consulta

A tentativa 9ea34c0 validou os 75 blobs e 50 intervalos, mas a ingestão recusou dois nomes com a palavra secrets. O leitor v1 permanece inalterado. Indexar 71 arquivos após as quatro exclusões. H05 e H06 continuam nas 50 consultas como erros de cobertura em todas as estratégias. A comparação não pode ser tratada como equivalente à execução histórica com 75 documentos.

## #93 — Detecção de segredos sobre 1f5bff6 (pré-registro)

A conferência dos critérios mostrou que o filtro só reconhece cabeçalhos PEM com prefixo de algoritmo. Reproduzir com fixtures sintéticas os formatos: PKCS#8 (simples e cifrado), bloco PGP, `github_pat_`, `gho_`, `ghu_`, `AKIA`/`ASIA` e chaves `sk-proj-`/`sk-ant-`. Aceite: todos detectados; texto que apenas cita prefixos ou chave pública permanece elegível; nenhuma saída pela API com PKCS#8. A lista é por padrão e não prova ausência de segredos. Rollback por reversão do commit, sem migração. Correção após revisão: só o trecho que contém o cabeçalho passa a responder STALE; os demais trechos da mesma chave ainda podem sair. Gerações publicadas antes deste filtro devem ser descartadas e reingeridas. O padrão limita a repetição para não estourar a pilha.
