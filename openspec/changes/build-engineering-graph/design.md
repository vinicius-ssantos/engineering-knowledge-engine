# Design — M14: grafo e inteligência estrutural

## Contexto
Grafo com procedência de símbolos, contratos, requisitos, ADRs, testes e consumidores; integrar GraphRAG com limites e prova de valor; não exigir banco novo.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[sync-authorized-sources](../sync-authorized-sources/proposal.md), [compile-evidence-context](../compile-evidence-context/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #108 — Definir modelo de grafo e proveniência multirrepositório
Modelo versionado de nós/arestas: repo, SHA, arquivo, símbolo, requisito, ADR, contrato, teste, consumidor; tipos de relação, confiança, observado/inferido/desconhecido. PostgreSQL primeiro.

Critérios: Schema e migrações reversíveis; cada relação tem fonte e versão; consultas autorizadas e limites de travessia; impedir mistura de revisões; fixtures ciclo, homônimos, relação ambígua e revogação.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/108

### #109 — Implementar extração de símbolos e dependências de código
Extrair classes, métodos, interfaces, imports, dependências e referências com AST/SCIP/LST qualificados; caminhos não resolvidos explicitamente desconhecidos; sem execução arbitrária de build do repo.

Critérios: Corpus Java com overload, generics, interfaces, código incompleto; medir precisão/cobertura de arestas e custo; hashes e linhas verificados; fallback textual; sem declarar call graph completo por análise estática.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/109

### #110 — Implementar inteligência de contratos e consumidores
Extrair contratos REST/OpenAPI, MCP tool schemas, eventos/JSON Schema e dependências declaradas em repos autorizados; relacionar produtor/consumidor por evidência, versão e compatibilidade. Sem chamada externa não autorizada.

Critérios: Fixtures de mudança de schema, nome, tipo, obrigatoriedade, versão, endpoint e consumidor desconhecido; precisão/cobertura e desconhecidos reportados; detectar referências sem inventar dependências; rollback extratores opcionais.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/110

### #111 — Relacionar requisitos, ADRs, OpenSpec e testes a implementações
Extrair links declarados e relações verificáveis; distinguir requisito vigente/proposto/superado e evidência de teste, produzir mapa de cobertura e contradições. Não promover texto recuperado a política.

Critérios: Fixtures requisito sem implementação, teste sem requisito, ADR superado, links quebrados e conflitantes; classificação e proveniência determinísticas quando possível; inferências rotuladas, nenhuma autorização gerada por modelo.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/111

### #112 — Integrar GraphRAG e inteligência arquitetural ao Context Compiler
Implementar recuperação por relações e multi-hop limitada; combinar lexical/vetorial e grafo em ablação; usar restrições e contratos versionados no bundle, com fontes originais.

Critérios: Consultas de impacto, arquitetura e símbolos em holdout; medir precisão de arestas, recall de evidências, p95, tokens e tarefa #87; testar ciclos, fan-out, revalidação de escopo/revogação; fallback sem grafo.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/112
