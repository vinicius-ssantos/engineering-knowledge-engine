## Why
O experimento preliminar (KE-M0/KE-M1) comparou lexical, vetorial e RRF sobre um snapshot estático. Para uso real é necessário indexação incremental acompanhando o Git, procedência por commit/caminho/linhas, e invalidação quando fontes são removidas, arquivadas ou revogadas — nenhum desses está implementado.

## What Changes
- Implementar indexação incremental acionada por mudanças no Git (novo commit, arquivo alterado/removido/renomeado).
- Registrar procedência por commit imutável, caminho e intervalo de linhas em cada chunk indexado.
- Classificar documentos (normativo, obsoleto, arquivado) e aplicar deduplicação de chunks equivalentes.
- Implementar invalidação e revogação: remover da recuperação fontes excluídas, arquivadas ou cuja revogação seja sinalizada.
- Implementar fusão RRF configurável entre lexical e vetorial como estratégia de recuperação híbrida padrão do protótipo.

## Impact
Depende da qualificação técnica de KE-M1 (protótipo isolado com pgvector e medições de recursos — ver `openspec/changes/local-retrieval-prototype`), hoje não qualificado. Testes de fontes alteradas/removidas/arquivadas/obsoletas e a comparação lexical/vetorial/híbrida exigem o protótipo de M1 funcionando com pgvector real; sem isso, esta change permanece em especificação, sem implementação qualificada.
