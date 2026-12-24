# Autorização, snapshot e egress no piloto KE-M11 (#93)

## Decisão

- **GO** para a fronteira local do piloto (credencial de serviço, loopback, banco descartável).
- **BLOCKED** para identidade atestada pelo Gateway e autenticação com consumidor externo. A verificação passa a ser feita na #95, onde o Gateway passa a ser obrigatório no E2E real consumidor→Gateway→KE, com identidade e escopo verificados. Isso não vale como PASS: sem essa evidência, não há operação integrada (contrato v1, §2).

Motivo da separação: o ambiente consultado em 10/12/2026 não tinha rota autorizada, e a #93 proíbe ampliar permissões ou substituir o Gateway. A alternativa, manter a #93 parada até a #95, travaria o fechamento da etapa 02, da qual a #95 depende.

## Evidência

Revisão `6d4dcc2025e4c4f954392acce6a1b7bb67c9abba`, JDK 21, Maven 3.9.11, PostgreSQL com a imagem pgvector fixada no workflow. `mvn -B clean verify`: 74 testes, 0 falhas, 5 ignorados (um de `KnowledgeApplicationTest` e quatro de `RecuperacaoPgVectorTest`, condicionais). OpenSpec 2.4.2, `validate deliver-trusted-retrieval --strict`: válida.

| Critério | Teste | Estado |
|---|---|---|
| Identidade forjada | `legadoNaoConfiaEmClaims`, `semCredencialOuCredencialFalsa`, `rejeitaJsonAmbiguoAntesDaBusca` | PASS |
| Path traversal e symlink | `rejeitaTraversalSymlinkSegredoERepoDivergente` | PASS |
| SHA, repositório e geração divergentes | `scopeRepoShaEGeracaoNaoPodemSerForjados`, `geracaoAusenteOuIncompletaBloqueia` | PASS |
| Corrida de revogação | `revogacaoDuranteBuscaImpedeEgress`, `revogacaoDuranteReadiness` | PASS |
| Cache | `autorizaHttpComLeitorRestritoERevogaSemCache` | PASS |
| Logs | o mesmo teste, caminhos de sucesso e negação | PASS nesses caminhos; falha (503) NOT_TESTED |
| Prompt injection | o mesmo teste: instrução volta como dado, sem conteúdo de outro repositório | PASS no KE; comportamento do consumidor NOT_TESTED |
| Limite serializado | `envelopeSerializadoLimitadoSemCortarTrecho` | PASS |
| Segredos | `FiltroSegredosTest`, `chavePrivadaPkcs8NaoSaiNemEntraNaConsulta` | PASS por trecho para PEM `PRIVATE KEY`, tokens GitHub, `AKIA`/`ASIA`, `sk-` de 48 caracteres, `sk-proj-`, `sk-ant-`, `api_key`/`password` simples e Bearer |
| Blobs exatos | `leBlobDoCommitNaoWorkspace` | PASS |
| Menor privilégio | role somente leitura no teste HTTP | PASS |
| Fallback não contorna negação | rota legada responde 403; `IntegracaoOptinServiceTest` | PASS |
| Autenticação fim a fim | HTTP local real | PASS local; Gateway BLOCKED |

## Achado corrigido

O filtro só reconhecia cabeçalhos PEM com algoritmo no nome. Uma chave PKCS#8 (`PRIVATE KEY` ou `ENCRYPTED PRIVATE KEY`), um bloco PGP e os formatos `github_pat_`, `gho_`, `ghu_`, `AKIA`/`ASIA` e `sk-proj-`/`sk-ant-` passavam. Os testes falharam antes da correção.

## Limites e rollback

- A detecção é por padrões e não prova ausência de segredos.
- O filtro examina cada trecho isolado na saída. Numa geração publicada antes da correção, só o trecho com o cabeçalho responde STALE; o restante da chave pode sair em outros trechos. **Descartar e reingerir gerações anteriores a este filtro.** A ingestão nova examina o arquivo inteiro.
- Não são detectados, entre outros: `DB_PASSWORD=`, senha ou `api_key` em JSON, `sk-svcacct-`, `sk-admin-`, `aws_secret_access_key`, credencial em URL, Slack, Google `AIza`, JWT solto, `glpat-` e PuTTY/SSH2.
- Há falsos positivos: documento que apenas cita o cabeçalho PEM ou o exemplo de chave da AWS é recusado e interrompe a publicação.
- O corpus piloto não foi reexecutado com o filtro novo, pois os clones não estão neste ambiente.
- CI: [execução em JDK 25](https://github.com/vinicius-ssantos/engineering-knowledge-engine/actions/runs/51645294123) sobre `1525bff10cdb82427bd3681dbbaa6620e6b0c980` (mesmo código de `6d4dcc2`) passou, com 74 testes, 0 falhas e 5 ignorados.
- Revisão independente: não exigida (projeto com um único operador). A change continua aberta.
- Rollback: reverter `6d4dcc2`; não há migração de dados.
