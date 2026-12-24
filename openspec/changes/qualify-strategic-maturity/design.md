# Design — M17: benchmark e release

## Contexto
Benchmark independente sem KE/KE corrigido/evoluído, qualidade e custo por sucesso; decisão de maturidade e release baseada em evidência, sem garantir nota.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[qualify-adoption-economy-operations](../qualify-adoption-economy-operations/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #125 — Executar benchmark estratégico independente de produtividade
Aplicar #87 em comparação pareada sem KE/baseline/KE evoluído; tarefas bug/feature/review/teste/impacto, dev e holdout separados, custos de preparação, todas tentativas, qualidade, precisão/frescor e incerteza. Não usar nota como métrica experimental.

Critérios: Piloto ≥12 tarefas e expansão conforme variabilidade; metas candidatas ≥90% recall por trecho, 100% revisão e referências nas fixtures, ≥30% redução tokens, ≥40% chamadas de descoberta, ≥20% tempo, taxa de conclusão superior à sem KE; fixar limiares/margens antes do ensaio, reportar falhas e IC; zero vazamento nas fixtures, sem claim quando desconhecido.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/125

### #126 — Gate de maturidade 9,5, release qualificada e plano de evolução
Consolidar entregas, evidências SHA, OpenSpec/ADRs, critérios de segurança, métricas de valor, adoção e operação; avaliar rubrica de propósito/utilidade/eficiência/eficácia/maturidade/integração. Fechar milestones somente se critérios satisfeitos ou disposição justificada, não por contagem.

Critérios: Relatório reproduzível com PASS/FAIL/BLOCKED/NOT_TESTED por capacidade, decisão GO/NO-GO/ADIAR e versão qualificada, rollback e gaps; nenhum GO se segurança, procedência, teste real ou qualidade mandatória falhar; nota 9,5 apenas avaliação qualitativa sustentada, nunca garantida.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/126
