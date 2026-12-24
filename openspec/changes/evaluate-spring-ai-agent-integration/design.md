# Design — Pesquisa: protocolo, baseline e compatibilidade

## Contexto
Pré-registrar protocolo, versões, riscos, fixtures e evidência histórica; reproduzir baseline original/corrigida e benchmark downstream à medida que entregas existam. Não bloquear correções pelo fechamento desta change.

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

### #27 — OpenSpec, ADRs e inventário de capacidades
Definir a change `evaluate-spring-ai-agent-integration`, escopo, modelo de ameaças, fronteiras de responsabilidade e matriz adotar/experimentar/adiar. Fixar referências upstream, licença, maturidade e versões; comparar com Java convencional e ADR 0001 do AES.

Critérios: OpenSpec strict válido; ADRs registram alternativas, rollback e não adoção em produção; roadmap atualizado; dependências das issues e critérios de aceitação vinculados ao SHA.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/27

### #29 — Baseline e protocolo de benchmark A/B/C
Fixar corpus, consultas, SHA, ground truth e modelos/configuração. Comparar A RAG atual, B adaptativo Java, C adaptativo Spring AI Agent; incluir consultas de código, ADR, bug, OpenSpec e multi-repo.

Critérios: Reproduzir baseline reportado de Recall@10 92% e p95 264 ms ou justificar diferença; medir MRR, Recall@10, p50/p95, tokens de contexto/remotos, chamadas, RAM, qualidade e erros; mesma carga e critérios para A/B/C; sem inventar dados ausentes.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/29

### #61 — Testcontainers e testes reais de integração
Avaliar integração de testes Spring AI/Testcontainers com PostgreSQL/pgvector, Ollama e doubles; fixar imagens/digests e modelos, separar testes offline dos dependentes de recursos.

Critérios: Reproduzir consulta vetorial e seleção por SHA, concorrência, falha de DB/modelo, isolamento e regressão; execução limitada por recursos, sem rede externa por padrão, cleanup; evidência CI no SHA exato e documentação de reprodução; não declarar teste executado se infraestrutura indisponível. Relacionadas #28 #29 #39 #46 #36.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/61

### #80 — Reconciliar baseline, evidências e gate de qualificação Java
A decisão M5 histórica registra vetorial 46/50 (92%), híbrido 37/50 (74%) e lexical 29/50 (58%); p95 idêntico nos três. QualificacaoRunner usa recall mínimo 0,80 e p95 500 ms enquanto o JSON M5 declara 0,85/2000 ms; seleciona primeiro arquivo de recursos e aceita QUALIFIED ou limites. M6 GO cita scripts/testes Python ausentes na árvore Java atual e revisão de dados pessoais por operador. Não invalidar retrospectivamente evidências; verificar quais continuam reproduzíveis e quais são históricas.

Critérios: Comparar manifesto e SHA dos artefatos, esquema de métricas, estratégia, ambiente, dados e código; uma política versionada para cada decisão, não aceitar artefato fora de escopo ou ausente; distinguir execução real, fixture, NOT_TESTED e histórico. Reproduzir lexical/vetorial/híbrido por trecho e tarefa no Java com PostgreSQL real; p95 por estratégia, intervalo de incerteza e holdout fixado; testar JSON adulterado, NaN/ausente, limiares divergentes, medição de recurso obsoleta/múltipla, M6 TTL/opt-in/exclusões e negativa de egress; reconciliar revisão independente e tratamento de dados pessoais com governança sem gate humano obrigatório (excluir conteúdo não qualificável). GO somente com evidência atual, rollback de mudança no gate sem apagar histórico. Relacionadas #29 #36 #39 #46 #61 #66 #79.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/80

### #81 — Qualificação contínua de versões e contratos Spring AI
Monitorar releases oficiais, BOM, changelog, advisories, milestones e PRs upstream; 2.1.0 é estável em 10/12/2026; 2.1.1 tem previsão 17/12, não é GA. Acompanhar PRs #7558 (consultas duplicadas), #7556 (ordem de junção), #7561 (streaming estruturado), #7565 (replay de texto aumentado) do upstream. Não assumir merge ou inclusão em release.

Critérios: Manifesto de dependências/versões e origem; matriz JDK 21/25 e Boot/BOM; fixture de regressão para cada contrato, APIs depreciadas, dependências transitivas/SBOM, teste offline e integração opt-in; comparação baseline vs candidato com qualidade/latência/recursos, rollback BOM; não atualizar produção automaticamente, nem instalar snapshots no caminho padrão. GO por release somente após CI e testes de contrato no SHA exato. Relacionadas #27 #28 #45 #53 #58 #61.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/81

### #87 — Benchmark de produtividade real dos agentes com e sem Knowledge Engine
Recall isolado não mede produtividade. Criar protocolo de tarefas de engenharia inspirado em SWE-bench (não usar leaderboard público como evidência local; limitações de contaminação e testes fracos). Comparar sem KE, KE baseline corrigido e KE candidato com mesmo agente/modelo/orçamento, snapshots isolados e testes independentes; usar corpus sintético ou explicitamente autorizado, separar holdout de memória de tarefas anteriores.

Critérios: Mínimo piloto proposto de 12 tarefas estratificadas (bug, teste, mudança, análise de impacto), repetir com sementes quando aplicável, registrar conclusão validada por testes e requisitos, tokens totais/cached/desconhecidos, chamadas, tempo, intervenções, regressões e custo; contrabalançar ordem, impedir acesso à solução ou testes ocultos e usar comparação pareada com incerteza. Sem modelos pagos sem autorização; local/doubles onde aplicável, marcar NÃO TESTADO se não houver inferência real. GO por ganho incremental medido sem regressão de qualidade ou segurança, limiares pré-registrados; rollback desligar KE candidato. Dependências #29 #33 #36 #44 #78 #80.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/87
