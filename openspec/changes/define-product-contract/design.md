# Design — M11: contrato de produto

## Contexto
Definir fronteiras, critérios, SLOs, identidade de fonte, estratégia de evidência e ADRs; aproveitar pré-registro de R0, sem depender de seu fechamento.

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
Decisões, edição de specs/ADRs, implementação, revisão automatizada independente quando aplicável, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. Revisão independente é automatizada por outra execução/agente ou mecanismo técnico apropriado, com evidência real; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #91 — Definir contrato de produto, OpenSpec e critérios de operação
Formalizar o serviço de conhecimento orientado a tarefas, identidade de fonte, geração, API versionada, escopo e estados de degradação. Resolver conflito de limiares e critérios históricos; registrar ADRs de fronteira e plano de rollback. Não duplicar #27 e #80: consumir suas evidências.

Critérios: OpenSpec validado; matriz capacidade→requisito→teste; contratos e SLOs pré-registrados; correlação de evidência ao SHA; limites de responsabilidade com Gateway, AES, Runtime e Git Authority; sem requisitos dependentes de framework específico.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/91
