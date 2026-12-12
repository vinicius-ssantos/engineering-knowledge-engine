# Recuperação por trecho no piloto KE-M11

**GO para o ranking por trecho da #92 no piloto isolado.** A estratégia candidata para o próximo ensaio é `hibrida` com k=60 pelo desempate de MRR pré-registrado. O consumidor deve enviar o modo explicitamente. A avaliação de adoção permanece NO_GO.

## Evidência de 12/12/2026

O [manifesto](../benchmark/manifesto-ranking-ke-m11.json) vincula a execução a `a36bd31e397bb33dd960eacb137b887693eba0c5`. O [relatório](../benchmark/ranking-ke-m11.json) contém posições, cardinalidades, amostras HTTP e hashes das quatro gerações. A aplicação selecionou 223 trechos em 71 documentos elegíveis. A cada consulta o cliente autorizou apenas um repositório e conferiu os bytes de cada resposta contra as linhas do blob fixado. Não houve divergência de escopo ou hash.

| Modo | Arquivo no top 10 | Intervalo no top 10 | MRR@10 do intervalo | p50 (ms) | p95 (ms) |
|---|---:|---:|---:|---:|---:|
| Lexical | 0/50 | 0/50 | 0 | 75,58 | 87,81 |
| Vetorial | 47/50 | 47/50 | 0,61472 | 230,28 | 355,09 |
| Híbrida | 47/50 | 47/50 | 0,61841 | 232,94 | 337,94 |

A posição zero marca ausência. Um trecho conta como acerto se o caminho coincide e as linhas intersectam o intervalo rotulado. O MRR usa a primeira posição com interseção e contribuição zero para ausência. O p95 é o 48º tempo em ordem crescente. Os dois modos com embedding acertaram 23/25 em português, 24/25 em inglês e 7/7 na classe técnica. As 50 consultas vêm de 25 pares correlacionados já observados. Cada erro muda a taxa em dois pontos percentuais. Uma execução por pergunta e estratégia não demonstra superioridade estatística, recall exaustivo ou SLA. As 246 amostras do host registraram 11,01 GiB livres no mínimo e 3.289 MiB de VRAM usada no máximo.

## Limites e decisões

- **Cobertura.** O inventário de 75 documentos inclui duas linhas longas demais para a representação v1 e dois caminhos recusados pela política. Os quatro documentos foram excluídos antes de medir o ranking. H05 e H06 permaneceram como erros de cobertura. H37 foi o terceiro erro nos modos com embedding. A avaliação histórica usou outros limites de escopo e agrupamento por arquivo. Seus resultados não compõem uma comparação pareada com estes números.
- **Lexical.** NO_GO para perguntas completas neste corpus. A consulta conjuntiva FTS em português não produziu candidatos. O teste com identificador raro isolado recuperou a linha correta sem chamar o modelo. Acrescentar um termo inexistente zerou o resultado. A comparação com campos de caminho e símbolo e Lucene permanece em #88.
- **Fusão.** H39 e H46 mudaram de posição entre as chamadas vetorial e híbrida. O modelo foi consultado separadamente. Sem candidatos lexicais, o ensaio não demonstra ganho atribuível ao RRF. Com o mesmo vetor em PostgreSQL, o teste verifica a ordem completa e o score 1/(60 + posição). Não atribuir a variação a uma causa específica sem medir os vetores das duas chamadas.
- **Alternativas.** Manter SQL exato e retorno direto. As gerações têm 31 a 84 trechos, abaixo do corte de 1.000 candidatos. ADIAR ANN e upsert alternativo até haver comparação de cardinalidade, custo e qualidade. Só há um modelo admitido. Outros modelos, advisors e produtividade com consumidor real estão NOT_TESTED. A questão de autorização externa permanece em #93 e #95.

## Reprodução e rollback

Em Windows com os [pré-requisitos do piloto](OPERACAO-KE-M11.md), mantenha os quatro clones irmãos nas pastas indicadas em [snapshots.json](../benchmark/snapshots.json), com os objetos locais. Use JDK 21, execute `./mvnw.cmd clean verify` e depois `./scripts/ke-m11-pilot.ps1 -BenchmarkRanking`. O piloto exige checkout limpo, modelo local, GPU, Docker e portas livres. A última linha JSON contém a execução nova. Preserve o relatório original. O teste BenchmarkRankingTest recalcula as métricas e verifica os hashes locais. Não autentica por si só a autoria da execução.

O CI usa a fixture PostgreSQL do workflow fundacao.yml. RecuperacaoConfiavelPgVectorTest reproduz o SQL histórico de 31a2eec sobre uma visão descartável. A consulta vetorial antiga falha com SQLSTATE 42P10. A consulta por caminho mistura duas revisões candidatas e devolve linha 1 para um acerto na linha 15. A v1 devolve linha 15 no SHA solicitado e score positivo. Os demais testes cobrem empates, adulteração, geração ausente e resposta vazia.

Para rollback, usar explicitamente `modo=vetorial` se a fusão regredir. Sem modelo, `modo=lexical` permite buscas pontuais e pode retornar evidência insuficiente. Desativar os perfis de consulta para encerrar a integração. Nunca reutilizar o índice legado ou contornar uma negação.
