# Design — M12: contrato e plano de contexto

## Contexto
Contrato tipado e planejador limitado; recuperação determinística antes de LLM, evidências por SHA, sem execução própria.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[qualify-first-consumer](../qualify-first-consumer/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #97 — Definir Task Context Contract e taxonomia de tarefas
Contrato tipado para bug, feature, review, análise de impacto e teste: intenção, requisitos, repo/ref/SHA permitido, identidade autenticada, capacidade do consumidor, orçamento, lacunas, evidências e status. Contexto não é ordem de execução.

Critérios: Schema versionado e testes de compatibilidade, campos obrigatórios, rejeição de escopo forjado, revisão indisponível e orçamento inválido; exemplos por tarefa; contratos sem dependência de provedor; sem autoridade de escrita.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/97

### #98 — Implementar planejamento determinístico de recuperação por tarefa
Orquestrar busca de requisitos, ADRs, contratos, símbolos, testes e restrições com adaptadores da recuperação corrigida; regra/heurística antes de LLM, expansão limitada e decomposição opcional; registrar o porquê de cada consulta.

Critérios: Fixtures com consultas simples/compostas, limite fan-out, dedup por identidade, escopo em cada busca, deadline, tratamento de contradição e falta de evidência; comparar seleção contra consulta única; nenhum loop ilimitado.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/98

## Pré-registro do compilador v1 sobre 9a44fce

`POST /api/v1/tarefa/contexto`, desligado por padrão (`ke.v1.tarefa.enabled`). Plano determinístico, sem LLM: objetivo completo, até quatro identificadores citados e até três termos longos; no máximo oito consultas, dentro do prazo. Categorias classificadas pelo caminho; normativo apenas `openspec/specs/`. Trechos inteiros, orçamento em bytes serializados, tokens `UNKNOWN`. Categoria obrigatória ausente gera `INSUFFICIENT_EVIDENCE`; presente mas sem espaço gera `BUDGET_EXHAUSTED`. Mesma autenticação e revalidação da API v1. Contradições não são avaliadas. Rollback: desligar a propriedade.

## Latência do pacote (pré-registro sobre 8fe0b09)

Medição anterior: 1,2 a 1,7 s por pacote, com embedding e duas verificações de snapshot em cada consulta. Aceite: p95 das 30 amostras aquecidas (seis tarefas, cinco repetições) até 500 ms, sem perder arquivo esperado nos pacotes de 50 KB e 20 KB (12/12). Alternativa a testar: semântica só na consulta do objetivo, demais lexicais, e uma verificação de snapshot antes e outra depois do plano. Se perder acerto, não adotar. Rollback por reversão.
