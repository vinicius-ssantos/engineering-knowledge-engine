# Quinta rodada — evolução contínua do Knowledge Engine

Data: 2026-12-10. Estado: PROPOSTA / NÃO QUALIFICADO.
Revisão examinada da main: `c8dadd878063148f3b610c43f57f42223776520c`. Épico #26, PR documental #62. Esta rodada mantém 52 issues na KE-M7 e abre seis avaliações em trilhas futuras propostas. Não altera código funcional, não executa benchmarks e não autoriza adoção.

## 1. Estado e correções de interpretação

O pom declara Java 21, Boot 4.2.0 e Spring AI 2.1.0 com starter Ollama, JDBC, Web, JSON, PostgreSQL e testes. CI usa JDK 25 e `mvn verify`. A ADR 0001 mantém Gateway como fronteira de identidade/autorização, Git/políticas determinísticas como autoridades; a ADR 0002 propõe recursos locais e JDK 25. Confirmar matriz 21/25 antes de atualizar dependências.

A fonte `benchmark/decisao-m5.json` reporta, para 50 consultas:

| Estratégia | Hits@10 | Recall@10 reportado | MRR | p95 quente reportado |
|---|---:|---:|---:|---:|
| Lexical | 29/50 | 0,58 | 0,4393 | 263,781 ms |
| Vetorial | 46/50 | 0,92 | 0,6348 | 263,781 ms |
| Híbrida | 37/50 | 0,74 | 0,5068 | 263,781 ms |

A decisão M5 recomenda vetorial. O 92% histórico não pode ser atribuído ao RAG híbrido atual. Latência idêntica exige rastreamento do protocolo original, não permite concluir equivalência de latência real. O JSON declara holdout candidato sem revisão independente; o relatório posterior de revisão automatizada registra 49 corretos e 1 duvidoso em outra revisão, não prova por si só independência ou reprodução das métricas. A conferência semântica documenta que os rótulos não são exaustivos e há pares PT-BR/EN sobre as mesmas fontes. Preservar holdout histórico e avaliar conjunto novo multirrótulo/multirrepositório com revisão independente verificável.

QualificacaoRunner.java no SHA examinado usa RECALL_MIN=0,80 e P95_MAX_MS=500; M5 JSON declara 0,85 e 2000. O runner verifica estratégia vetorial, seleciona o primeiro arquivo de recursos encontrado e aceita QUALIFIED ou limites de recursos; não comprova ligação do artefato ao SHA atual nesse método. Seus testes exercitam os JSONs existentes, não reproduzem a recuperação. O histórico M6 GO aponta scripts/testes Python que já não estão na árvore atual (migração Java); nota M6 exige revisão prévia do operador para dados pessoais, enquanto AGENTS proíbe gate humano obrigatório. Reconciliar sem reduzir privacidade: excluir dados não qualificáveis e manter opt-in e controle de egress. Estes fatos não revogam retroativamente decisões históricas, mas bloqueiam inferência de qualificação atual sem teste. #80 investiga e corrige.

IngestaoCorpusRunner incrementa contador após chamada indexar; ServicoIngestao calcula embedding antes do INSERT ON CONFLICT DO NOTHING. Contador pode incluir tentativas sem nova inserção; testar reprocessamento e modelo/digest antes de otimizar. A inspeção não comprova custo ou corrupção em produção.

## 2. Novidades upstream e manutenção de versões (#81)

A página de releases oficial aponta v2.1.0 como Latest, publicada 20/11/2026, commit 53489c3. A milestone upstream 2.1.1 tem data prevista 17/12/2026 (na consulta 19/29 issues fechadas), não é lançamento garantido. Não atualizar para SNAPSHOT nem presumir que propostas serão incluídas na release.

PRs abertas em 10/12/2026, aguardando triagem:
- https://github.com/spring-projects/spring-ai/pull/7558 — duplicação de consultas expandidas; fixture #53.
- https://github.com/spring-projects/spring-ai/pull/7556 — ordem de concatenação dos documentos; fixture #53.
- https://github.com/spring-projects/spring-ai/pull/7561 — validação de saída estruturada em streaming; fixture #45.
- https://github.com/spring-projects/spring-ai/pull/7565 — replay do texto aumentado em sessão; fixture #43.

Acompanhar release notes, tags, BOM, advisories, compatibilidade e testes de contrato. Fixar release e SHA, comparar candidato com baseline corrigida, validar JDK 21/25 e dependências transitivas, medir qualidade/custo/latência, manter rollback BOM e perfis opt-in. Nenhuma PR aberta é funcionalidade estável. Revalidar estado upstream no momento do experimento.

## 3. Novas trilhas de avaliação

Não ampliar indefinidamente a KE-M7; ela mantém as 52 avaliações técnicas originais e é inventário/qualificação de capacidades. As trilhas abaixo são propostas de planejamento, NÃO milestones nativas criadas. A execução de #80/#81 pode preceder a conclusão da pesquisa M7: não existe dependência circular.

| Trilha proposta | Issue | Prioridade | Escopo |
|---|---|---|---|
| KE-M8 — Qualificação e evolução de versões | #80 | P0 | Reconciliar baseline, evidências e gate Java |
| KE-M8 | #81 | P0 | Qualificar releases/contratos Spring AI continuamente |
| KE-M9 — Ingestão confiável | #82 | P1 | Spring Batch 6.1 e ingestão reiniciável |
| KE-M9 | #83 | P1 | Eventos transacionais e invalidação confiável |
| KE-M10 — Inteligência estrutural modular | #84 | P1 | Spring Modulith e verificação de arquitetura |
| KE-M10 | #85 | P1 | OpenRewrite LST/type attribution |

### KE-M8 — evidência antes da adoção

#80: manifesto de qualificação versionado com SHA de código, fontes, modelo/digest, corpus/holdout, estratégia, versão do gate, recursos e ambiente. Limiares definidos antes do ensaio, sem misturar políticas incompatíveis. Reproduzir por arquivo/trecho/tarefa; separar métricas de recuperação e efeito de geração. Usar fixtures negativas para artefatos ausentes, divergentes, adulterados, obsoletos, medições múltiplas, não finitas e limiares contraditórios. Revalidar opt-in, TTL, exclusões, privacidade e revisão independente M6 no Java. Estados PASS/FAIL/NOT_TESTED/BLOCKED/HISTORICO explícitos. GO somente em escopo qualificado; não apagar histórico. Alternativa: aproveitar gate Java existente com contrato e testes, sem framework adicional obrigatório. #81 complementa o ciclo de manutenção.

### KE-M9 — processamento e eventos

#82 Spring Batch 6.1 GA (19/11/2026), infraestrutura complementar ao Spring AI. Avaliar JobRepository persistente e processamento por chunks para ingestão: validar manifesto, extrair, gerar embeddings, persistir geração e publicar. JobParameters com repo/SHA/digest/versão; evitar transação de banco mantida durante inferência. Comparar runner Java corrigido e Batch. Simular crash antes/depois de gravação e resposta do modelo, restart, concorrência e cancelamento. A geração parcial nunca fica visível; medir inseridos, ignorados, reprocessados, chamadas, throughput, RAM/VRAM e p95. Restart não implica exactly-once; idempotência e publicação atômica permanecem responsabilidades próprias. Sem novo scheduler de agentes, rollback para runner opt-in. Dependências #41 #61 #66 #71 #79.

#83 Spring Modulith Event Publication Registry, alternativa ao fluxo síncrono e outbox simples. Eventos de geração publicada/revogada/invalidação com ID, escopo e versão monotônica; sem payload sensível nem broker obrigatório. Medir tempo de propagação, backlog, custo, repetição e recuperação. Revogação deve bloquear acesso imediatamente no ponto de consulta mesmo se evento atrasar. Registro/republicação não garantem exactly-once; consumidor idempotente e revalidação de autorização são obrigatórios. Não substituir journal operacional. Dependências #32 #46 #66 #70 #77.

### KE-M10 — modularidade e compreensão de código

#84 Spring Modulith verifica ciclos e acessos entre módulos; comparar com ArchUnit/testes Java simples. Proposta de módulos internos: ingestão, recuperação, evidência, segurança, inferência e qualificação. Definir APIs, dependências, perfis opt-in e testes de fronteira; medir acoplamento, build/startup e regressão. Não criar microsserviços por padrão, nem dividir pacote sem ganho verificável. Manter contrato atual e rollback incremental. Dependências #27 #35 #59 #67.

#85 OpenRewrite Lossless Semantic Trees e type attribution (biblioteca complementar, não Spring AI nativo). Comparar com AST JavaParser de #40 e grafo #63 em classpath fixado; distinguir referências estáticas, chamadas potenciais e relações observadas. Corpus com overload, genéricos, interfaces, símbolos homônimos, dependências ausentes e código incompleto. Medir precisão/cobertura, desconhecidos, RAM, tempo e impacto no GraphRAG; SHA/linhas para arestas, sem inferir relação sem fonte. Começar somente leitura; receita de mudança somente como diff em sandbox autorizado, não alterar consumidores automaticamente. Confirmar licença/versões e compatibilidade, rollback AST.

## 4. Refinamentos nas issues existentes

- #46: Spring Security OAuth2 Resource Server JWT, candidato para validação local de issuer/audience/assinatura/expiração/escopo, somente se compatível com contrato Gateway. Não substituir autoridade nem introduzir JWT obrigatório sem evidência.
- #78: RelevancyEvaluator e FactCheckingEvaluator documentados no núcleo Spring AI; avaliar modelo local especializado (exemplo Bespoke Minicheck) e verificação determinística de referências. Relevância não é suporte factual; juiz probabilístico não é autorização.
- #29/#36: corrigir interpretação M5, qualificação atual depende de #80; pesquisa pode concluir NO-GO/ADIAR.
- #45/#53/#43: regressões upstream descritas acima.
- #40/#63: compartilhar experimentos OpenRewrite #85.
- #26: trilhas e dependências.

## 5. Critérios transversais

Fixar versões, licenças, SHA e compatibilidade em OpenSpec/ADRs; comparar alternativas simples e manter rollback. Priorizar #80 e #81, segurança #46, snapshots #66 e testes #61. Não exigir adoção das bibliotecas. Sem gates humanos obrigatórios, sem bypass de permissões, sem chamada paga não autorizada, sem novas superfícies públicas ou alterações de outros projetos. Não confundir CI documental com benchmark ou validação da arquitetura. Nenhum teste executado nesta rodada.

## Referências oficiais e repositório

- https://github.com/spring-projects/spring-ai/releases
- https://github.com/spring-projects/spring-ai/milestones
- https://github.com/spring-projects/spring-ai/pulls
- https://spring.io/blog/2026/11/19/spring-batch-6-1-0-available-now/
- https://docs.spring.io/spring-batch/reference/job/configuring-job.html
- https://docs.spring.io/spring-batch/reference/step/chunk-oriented-processing/configuring.html
- https://docs.spring.io/spring-modulith/reference/events.html
- https://docs.spring.io/spring-modulith/reference/verification.html
- https://docs.openrewrite.org/concepts-and-explanations/lossless-semantic-trees
- https://docs.openrewrite.org/reference/type-attribution
- https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html
- https://docs.spring.io/spring-ai/reference/api/testing.html
- main no SHA registrado: pom.xml, AGENTS.md, docs/adr/0001-boundary.md, docs/adr/0002-local-resources.md, docs/REVISAO-SEMANTICA-HOLDOUT.md, benchmark/decisao-m5.json, benchmark/decisao-m6-adocao.json, benchmark/revisao-automatizada-holdout.json, openspec/archived/java-only-migration/tasks.md, src/main/java/br/com/vinicius/knowledge/{QualificacaoRunner,IngestaoCorpusRunner,ServicoIngestao,ServicoRecuperacaoHibrida}.java.

## Bloqueios de publicação

Gateway respondeu anteriormente POLICY_BLOCKED/repo_not_allowed para criar milestone; a consulta atual de autorização do nome público retornou TOOL_NOT_ALLOWED, e a lista nativa confirma somente KE-M0–KE-M6. Não alterar allowlists, usar outra rota para contornar negação ou declarar associação realizada. O GitHub direto está autorizado para issues e documentação; as seis novas issues não têm milestone nativa. A PR #62 estava aberta, CI anterior passou, nenhuma revisão retornada; esta rodada altera SHA e exige nova qualificação.
