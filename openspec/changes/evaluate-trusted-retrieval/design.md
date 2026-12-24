# Design — Pesquisa: recuperação correta e segurança

## Contexto
Reproduzir falhas em fixtures; comparar controles de identidade, revisão, chunks, egress, leitura de objetos e ingestão segura. Produzir decisão por controle, não duplicar implementação M11.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
Nenhum predecessor de fechamento; observar pré-requisitos de artefato abaixo.

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #39 — Recuperação por chunk e correção do ranking atual
Auditar ServicoRecuperacaoHibrida: seleção do primeiro chunk por caminho, score 0.0, FTS sem ORDER BY, DISTINCT com distância vetorial, empate RRF e filtro de commit. Corrigir apenas após reprodução e testes; preservar API e procedência.

Critérios: Testes reais PostgreSQL/pgvector; consulta cujo trecho relevante está no meio do arquivo; ranking estável e score rastreável, isolamento por repo/SHA/modelo, casos de múltiplas revisões e regressão da baseline #29. Distinguir métrica por arquivo e por trecho.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/39

### #46 — Segurança e isolamento de memória/cache e API
Revisar identidade/escopo/reposNormativos fornecidos no corpo do ContextoApiController e fronteira autenticada do Gateway; validar prevenção de cache poisoning, acesso cross-tenant, prompt injection e egress por bytes/tokens. Verificar advisory CVE-2026-59417 e versão afetada/corrigida em fonte oficial antes de concluir exposição.

Critérios: Testes negativos com identidade/escopo forjados, acesso direto, revogação, cache segregado por identidade/escopo/repo/SHA/versão, telemetria sanitizada, fail-closed e limites por destino; nenhum segredo ou conteúdo não autorizado em fixtures. Bloqueia adoção externa; não presumir vulnerabilidade explorável sem verificar fronteira. Relacionadas #32 #35 #36.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/46

### #66 — Ingestão imutável e integridade de snapshots Git SHA
Auditar IngestaoCorpusRunner: lê commit do inventário, mas Files.readString do workspace sem verificação explícita de correspondência no método observado. Confirmar controles externos; avaliar leitura de objetos Git na revisão solicitada, identidade do repo, hash SHA-256 do conteúdo, manifesto e publicação atômica de gerações com rollback.

Critérios: Reproduzir inventário A com workspace B/dirty em fixture; rejeitar divergências, SHA inexistente, path traversal, symlink, repo incorreto e falha parcial; verificar hash e conteúdo contra objeto Git; nenhuma geração incompleta visível; recuperação/rollback e logs fiéis de indexação. Relacionadas #29 #39 #41 #46 #61. Não presumir que inconsistência ocorreu em produção.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/66

### #67 — VectorStoreRetriever e segregação de permissões
Avaliar interface de recuperação somente leitura do Spring AI, confirmar API real; separar contratos Java e credenciais do banco (consulta SELECT, ingestão escrita delimitada, migração separada), sem substituir autorização de escopo. Auditar IntegracaoOptinService e deduplicação por caminho/repo/SHA.

Critérios: Fixtures com consulta tentando mutação, escrita fora de escopo, revogação, falha de autenticação, caminhos iguais em repos distintos, fallback e procedência; comprovar restrições no PostgreSQL real; sem ampliar permissões nem confiar apenas no tipo Java. Relacionadas #32 #35 #46 #61.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/67

### #74 — ToolContext e identidade autenticada nas ferramentas
Avaliar ToolContext do Spring AI para transportar identidade, escopo, revisão, correlação e orçamento provenientes de fronteira confiável sem incluí-los no schema de argumentos do LLM. Separar parâmetros de busca não confiáveis dos atributos autoritativos. Revisar ContextoApiController e IntegracaoOptinService sem presumir falha explorável.

Critérios: Fixtures com identidade/escopo forjados, contexto ausente, manipulação de parâmetros, chamadas concorrentes e revogação; falha fechada, revalidação no serviço proprietário, sem segredo em prompt/log/resultado. Demonstrar que ToolContext não autentica por si só. Relacionadas #35 #42 #46 #57 #67.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/74

### #79 — Ingestão segura de documentos e limites de processamento
Avaliar leitores Spring AI/Tika/PDF e dependências transitivas somente após verificar advisories e versões afetadas/corrigidas em fontes oficiais (candidatos CVE-2026-59337/59338/59339/59340/59361/59417). Identificar exposição real do projeto; incluir limites de tipo, tamanho, páginas, tempo, memória, recursão, descompressão e caminhos.

Critérios: Fixtures sintéticas seguras de documentos malformados, conteúdo compactado excessivo, tipo não permitido, parser timeout, falha parcial e metadados não confiáveis; isolamento e cleanup, sem exposição de segredos ou publicação parcial; SBOM/dependências e evidência de patch, sem alegar vulnerabilidade sem confirmar uso/versão. Relacionadas #40 #46 #60 #61 #66 #70.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/79
