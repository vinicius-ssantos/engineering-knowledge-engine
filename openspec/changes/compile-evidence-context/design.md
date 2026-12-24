# Design — M12: montar contexto econômico

## Contexto
Bundle autorizado com referências, lacunas, requisitos, restrições, tokens e bytes; compressão segura, fonte original e status de insuficiência.

## Decisões candidatas
- Escolher a implementação mais simples que satisfaça requisitos e testes. Java 21 / Spring AI 2.1.0 e PostgreSQL são baseline declarada; fixar versões efetivas e justificar qualquer alteração.
- Preservar Git e Gateway como autoridades de revisão/identidade e AES/Runtime como autoridades de execução e orçamento. KE fornece conhecimento e evidência, não autoriza efeitos externos.
- Separar comportamento normativo de dados recuperados; manter escopo e revogação; decisões de IA não substituem verificações determinísticas.
- Registrar ADR ou decisão técnica quando alternativas divergirem; a IA pode editar esta proposta com evidência e sem gate humano.

## Dependências
[define-task-retrieval](../define-task-retrieval/proposal.md)

## Estratégia de validação e rollback
Pré-registrar fixtures, métricas e limites antes do holdout; usar dados autorizados e perfil isolado; executar testes reais quando exigidos. Registrar versões, SHA, comandos, artefatos, falhas e resultados desconhecidos. Usar flags, migrações reversíveis, baseline anterior e restauração testada quando aplicável. Se alternativa mais simples for suficiente, registrar NO-GO/ADIAR das demais.

## Governança
Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

## Escopo técnico por issue

### #99 — Implementar montagem de pacote de contexto com evidências
Construir bundle tipado de requisitos, código, contratos, testes, restrições, decisões e lacunas; resolver conteúdo original autorizado por SHA/hash/linhas; classificar normativo somente por política confiável; distinguir fato/hipótese e contradição.

Critérios: Validação de cada referência e hash, nenhuma citação inexistente, estado INSUFFICIENT_EVIDENCE quando necessário, testes de fontes contraditórias/revogadas e arquivos homônimos; saída reproduzível com mesma geração e configuração.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/99

### #100 — Implementar orçamento de contexto, seleção e compressão segura
Aplicar limites bytes/tokens e reserva por consumidor, relevância/diversidade, dedup, seleção estrutural extrativa, preservação de evidência e restrições críticas; compressor aprendido opcional apenas se qualificado.

Critérios: Medir tokens reais/estimados, bytes serializados, p95, qualidade e custo; fixtures código/Unicode, negações, condições de segurança e pacote insuficiente; não truncar silenciosamente requisitos, não omitir restrições; rollback seleção não comprimida dentro de limite.
Refinamentos e referências: https://github.com/vinicius-ssantos/engineering-knowledge-engine/issues/100
