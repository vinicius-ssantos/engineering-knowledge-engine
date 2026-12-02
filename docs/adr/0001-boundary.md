# ADR 0001 — Limite do serviço de conhecimento

Estado: Proposta.

Serviço Java/Spring AI separado atrás do Repo Research MCP existente. Gateway permanece limite de identidade e autorização; a recuperação aplica o escopo autorizado independentemente. Git e políticas determinísticas permanecem autoridades. Sem nova superfície pública, autoridade de escrita ou deploy automático. Comparar recuperação lexical, vetorial e híbrida antes de adoção permanente. Rejeitar fontes revogadas, desatualizadas ou não autorizadas. Não ingerir segredos nem varrer workspace arbitrariamente. Nenhuma decisão de política gerada por LLM.
