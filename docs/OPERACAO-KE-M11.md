# Operação local KE-M11

Escopo: piloto descartável, não implantação compartilhada, integração Gateway ou autorização de produção. Contrato: CONTRATO-PRODUTO-KE-V1.md. Política: benchmark/politica-ke-m11.json.

## Execução reprodutível

1. Checkout limpo de revisão autorizada. JDK 21, Maven wrapper, Docker e Ollama local. Não instalar serviços/modelos nem alterar os compartilhados.
2. Execute `mvnw verify`. Em Windows, `scripts/ke-m11-pilot.ps1` cria banco próprio e inicia apenas processos próprios; exige cinco amostras RAM >= 8 GiB, disco >= 15 GiB, digest exato; interrompe subprocessos próprios em RAM < 4 GiB ou timeout de 180 s por ingestão. Não qualifica VRAM de forma contínua; timeout de HTTP é 30 s. A leitura pré/pós do digest supõe armazenamento local confiável, não é uma atestação atômica.
3. Banco novo: aplicar `src/main/resources/db/schema-v1.sql`; não promover dados legados. Papel escritor: SELECT/INSERT nas tabelas e USAGE/SELECT na sequência; leitor: SELECT nas tabelas. Não conceder UPDATE/DELETE a esses papéis. Operador de banco privilegiado permanece na fronteira confiável.
4. Ingestão: perfis `recuperacao-pgvector,ingestao-corpus`, propriedades `ke.v1.repo-root`, `ke.v1.manifest-file`, `ke.v1.allowed-repository`, `ke.v1.allowed-commit`. Manifesto JSON com repository, commitSha e paths explícitos; somente blobs do commit. A geração é o SHA256 do manifesto de chunks publicado atomicamente.
5. Serviço: perfis `recuperacao-pgvector,contexto-api`, datasource do leitor, grant externo absoluto em `ke.v1.grants-file`; somente loopback. Credencial de alta entropia externa ao Git; no arquivo, grants com tokenSha256, identity, repository, commitSha, generation, expiresAt UTC e revoked. Não aceitar claims do corpo como identidade. Não registrar segredos, grants, consulta ou conteúdo bruto. Para revogar, substituir atomicamente a política; o serviço revalida antes de responder.
6. POST /api/v1/contexto: Authorization Bearer + JSON repositorio, commitSha, geracao, consulta, modo lexical/vetorial/hibrida, kRrf e limite. Conteúdo marcado nao_confiavel. DENIED nunca aciona fallback. STALE/UNAVAILABLE não são sucesso. Limite serializado de 50 KB.

## Saúde e diagnóstico

GET /api/v1/health/live retorna UP sem dados. GET /api/v1/health/ready exige Bearer e os parâmetros repositorio, commitSha e geracao; READY exige snapshot verificável, digest local e autorização revalidada. DENIED/UNAVAILABLE não indicam readiness.

## Rollback e recuperação

Desabilitar o opt-in e interromper somente os processos próprios. Não reabilitar a rota antiga como bypass. Descartar somente o container de piloto e seus arquivos temporários. Em persistência autorizada, fazer backup com pg_dump e restaurar em banco isolado, mantendo papéis segregados e validando manifesto/generation, hashes e consultas antes de promover. Backup/restore e consulta real passaram em banco descartável; ambiente persistente permanece não qualificado.

## Evidência e limitações

O piloto real é smoke de ingestão e três modos HTTP, não holdout representativo, nem execução de tarefa por consumidor. Não extrapolar latência isolada para p95. Autenticação de serviço local não é OAuth Gateway; o adaptador real permanece #95. O gate #96 deve bloquear GO sem o corpus, métricas por estratégia e evidência de consumidor. Sem gates humanos; decisões por testes e autorização técnica.

## Política e saída da API v1

Use um único objeto JSON por arquivo de política e por requisição. Chaves repetidas, campos desconhecidos e conversões de tipo são rejeitados. Informe `revoked` como booleano e `limite` e `kRrf` como inteiros. A política inválida nega acesso. Para revogar todos os consumidores, substitua atomicamente o arquivo por `{"grants":[]}`. As respostas de contexto e de prontidão enviam `Cache-Control: no-store`.

O teste `autorizaHttpComLeitorRestritoERevogaSemCache` usa somente o banco descartável `ke_m11_fixture` do CI, com uma role de leitura temporária. Não conceda criação de roles ao processo da API. O teste verifica isolamento entre dois repositórios, texto não confiável, revogação e ausência dos marcadores privados nos logs capturados. O teste cobre a credencial local do piloto. A integração com o consumidor externo continua em #95.

## Falhas isoladas e recuperação (#94)

No Windows com PowerShell 7.4+, JDK 21, Docker e uma GPU NVIDIA, execute `./mvnw.cmd clean verify` e depois `./scripts/ke-m11-pilot.ps1 -IsolatedFailureTest` em processo dedicado. Use a imagem pgvector fixada no workflow, previamente disponível. As portas locais 11434, 18083 e 55439 devem estar livres. Caso já exista um Ollama em uso, adie o ensaio. A opção copia o manifesto local e os blobs verificados de qwen3-embedding:0.6b para armazenamento temporário. Não faz download de modelo nem interrompe um Ollama existente.

O teste desabilita conexões apenas na base descartável restaurada, recupera o acesso e encerra o Ollama do próprio ensaio. A prontidão deve sinalizar indisponibilidade nas duas falhas. A busca lexical continua operando sem modelo. O script encerra os processos e o contêiner próprios na saída. Para rollback, desative o perfil contexto-api e reverta a alteração do piloto.

O JSON final registra hashes do dump e dos dados, amostras de RAM livre e VRAM usada no host e cinco latências aquecidas por estratégia. O p95 por posto mais próximo é o máximo dessas cinco consultas. Os valores descrevem apenas esse ensaio curto. As leituras são pontuais e incluem outros processos do host. A contagem de tokens permanece UNKNOWN.

O timer Micrometer `ke.recuperacao` mede o total, a verificação inicial do snapshot, a busca lexical, o embedding, a busca vetorial, a fusão e a revalidação conforme o modo. As únicas dimensões são modo, etapa e resultado (OK ou ERRO). A aplicação usa um registro em memória quando não há outro configurado. Não há endpoint público de métricas.

### Resultado do piloto de 12/12/2026

O [relatório da revisão 1de4dda](../benchmark/evidencia-ke-m11-falhas-isoladas.json) registra o hash do JAR compilado com JDK 21, PostgreSQL 17.12 e pgvector 0.8.7. O primeiro ensaio em dacc392 expirou ao consultar o catálogo em inicialização. Após aguardar a resposta do catálogo em 679f4f8, os 26 controles passaram. A repetição com a instrumentação em 1de4dda também passou. O build limpo com o banco de teste v1 executou 62 testes sem falha e ignorou cinco testes condicionais. O teste snapshotInvalidoNaoReady verifica que a falha de validação da geração impede prontidão.

| Modo | p50 aquecido (ms) | p95 aquecido (ms) |
|---|---:|---:|
| Lexical | 78,01 | 83,44 |
| Vetorial | 182,85 | 355,33 |
| Híbrido | 198,96 | 209,08 |

Amostra de cinco trechos, uma consulta repetida e 50 leituras do host. Mínimo de 11,179 GiB de RAM livre e máximo observado de 3.233 MiB de VRAM usada. GO para operação descartável local da #94. A decisão sobre adoção continua pendente de avaliação independente e consumidor real.
