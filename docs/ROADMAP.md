# Roadmap

## Concluído

- Fundação: snapshots fixados, protocolo de benchmark, ameaças e recursos.
- Baseline lexical e protótipo Spring AI/Ollama (embedding qwen3-embedding:0.6b).
- Indexação incremental versionada, RRF híbrido (k=60), procedência e invalidação.
- API de contexto REST (`POST /api/contexto`) e limite de conteúdo; a autorização efetiva e a classificação de confiança dependem de correção antes de uso operacional.
- Integração opt-in com fallback silencioso e deduplicação por caminho.
- Avaliação histórica vetorial: 92% Hit@10 e p95 264ms em holdout candidato; não qualifica o SHA atual.
- Ingestão opt-in de código, issues e PRs (multi-repo: 30 repositórios indexados).
- Refactor: pipeline 100% Java, identifiers em inglês, OpenSpec arquivado.
- **Changes de hardening arquivadas**: parte das funcionalidades está no código atual (chunk overlap, filtro de injeção, FTS configurável, Flyway, métricas e índice HNSW), mas os `tasks.md` mantêm itens sem evidência/implementação completa. O arquivamento não deve ser tratado como prova de conclusão.

---

## Próximas changes (priorizadas por impacto)

As 10 changes históricas foram arquivadas. A change `harden-m0-qualification` permanece aberta. O produto ainda não está qualificado para adoção: as evidências de KE-M0 são insuficientes.

---

## Pendências de qualificação

- **API: autorização e confiança**: a implementação local associa um token a um principal e escopo configurados no servidor, e ignora alegações de identidade, escopo e classificação no corpo. Faltam revisão automatizada, validação do SHA final e qualificação antes de exposição operacional; a política atual suporta um único principal.
- **API: limite de egress**: a resposta serializada completa é limitada em bytes UTF-8; respostas acima do orçamento retornam HTTP 413 sem corpo. A qualificação depende dos gates no SHA final.

- **KE-M0: requalificar**: a decisão está corrigida para NÃO QUALIFICADO em `DECISAO-KE-M0.md`. O gate Java atual não valida todos os critérios KE-M0 e o verificador Python citado não existe no HEAD.
- **Revisão semântica independente**: obter avaliação independente e verificável das consultas, mantendo o holdout congelado; complementar com um conjunto separado de tarefas multirrepositório e múltiplos rótulos.
- **Recursos e CI**: executar medição controlada de RAM/VRAM e impacto de CI com evidência reproduzível ligada ao SHA. Interromper de forma segura se o orçamento local não permitir.
- **Ferramentas de qualificação**: substituir e validar os scripts históricos removidos de preparação de revisão, medição de recursos e experimentos antes de repetir esses procedimentos; há pré-verificação Java de recursos, que não realiza a medição. Os relatórios históricos não comprovam reprodução no HEAD atual.
- **PR #25 e CI**: conflitos resolvidos; JDK 21/25 passaram nos últimos SHAs verificados. Dependency Review retorna 403 também em consulta direta com uma conta administrativa. A action exige cobertura GitHub Advanced Security para repositórios privados, mas a resposta 403 não identifica se a causa é licença, configuração ou outra restrição. Investigar acesso e confirmar o check no SHA final antes de integrar; não desativar nem contornar o gate.
- **Integração com banco no CI**: o workflow inclui testes de PostgreSQL/pgvector e HTTP com dados e embeddings sintéticos. A execução remota e seus resultados devem ser confirmados no SHA candidato.
- **IntelliJ local**: recarregar o projeto Maven após a correção do módulo Java e confirmar que as dependências e símbolos foram indexados.

## Backlog futuro (não priorizado)

- **Upgrade de modelo**: qwen3-embedding:4b quando hardware permitir (salto significativo no MTEB multilingual).
- **Spring AI QuestionAnswerAdvisor**: adotar o pipeline declarativo do Spring AI para Micrometer-native tracing.
- **Fusão α-weighted**: alternativa ao RRF para corpora onde vetorial lidera claramente o lexical.
- **API versioning**: prefixo `/v1/` + content negotiation para evolução sem quebra.
- **Multi-tenant**: isolar índice por workspace/organização.
- **Re-indexação incremental**: detectar mudança de modelo e re-indexar apenas chunks afetados.
- **FaithfulnessEvaluator**: amostrador para 10% das queries — requer tabela `ke_evaluation` (Flyway V2).
- **Rate limiting**: Bucket4j com `ke.rate-limit.requests-per-minute=60` (adiado de security-hardening).
- **OllamaHealthIndicator**: health check `/actuator/health` — adiado; HealthIndicator removido no Spring Boot 4.x.
- **Re-indexação com overlap**: re-ingestão do corpus com `TextChunker(2000, 300)` para aproveitar o novo chunking.
