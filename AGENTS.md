# Orientações aos agentes

Idioma da documentação, ADRs, especificações, issues e relatórios: português brasileiro. Identificadores, APIs e comandos permanecem no idioma técnico original.

A execução é autônoma por IA: não introduzir aprovação humana, revisão humana obrigatória, espera manual, CODEOWNERS obrigatório ou environments com revisores humanos. A qualificação é baseada em testes reproduzíveis, validações OpenSpec, evidências ligadas ao SHA, conferência do diff pelo próprio agente e decisão determinística. Falhas técnicas bloqueiam avanço; não fabricar evidências nem contornar controles de acesso externos. Não ampliar permissões, alterar serviços compartilhados, indexar segredos ou publicar conteúdo privado sem autorização. Não integrar à produção antes de qualificação.

OpenSpec define requisitos funcionais. ADRs propostas não são decisões qualificadas. Trabalhar por branch e PR, validar o SHA efetivo, registrar resultados e manter rastreabilidade. A ausência de proteção remota não equivale a autorização para ignorar gates técnicos.

## Autonomia decisória e ordem de execução

Decisões, edição de specs/ADRs, implementação, conferência do próprio diff, qualificação e integração podem ser realizadas por IA autorizada. Não há aprovação, assinatura, revisão, espera, CODEOWNERS ou gate humano obrigatório. A IA registra alternativas, justificativas, evidências no SHA e rollback; pode revisar a própria proposta e escolher GO/NO-GO/ADIAR conforme critérios técnicos pré-registrados. O projeto tem um único operador: não se exige revisão independente, humana ou por outro agente; o próprio agente confere o diff e usa o CI no SHA como evidência; não fabricar parecer. Falha técnica ou autorização ausente bloqueia somente o escopo afetado; não contornar controles externos nem ampliar permissões, custos ou implantação sem autorização vigente.

O agente SHALL consultar docs/estrategia/ROADMAP-IMPLEMENTACAO.md e implementation-order.json, selecionar trabalho elegível pelas dependências e atualizar o plano, OpenSpec, ADRs, issues e documentação quando necessário. Nenhum documento, proposta, configuração ou decisão técnica exige edição ou aprovação humana obrigatória; preservar controles de autorização externos e gates técnicos. Não parar por dependência de pesquisa opcional; selecionar alternativa simples qualificada. Toda alteração deve ser rastreável, validada e reversível. Os estados BLOCKED/NOT_TESTED não equivalem a GO.

## Ficha do projeto

`docs/FICHA.md` é o resumo oficial do projeto e alimenta o mapa consultado pelo KE.

- Todo PR que mude o que ela descreve (dependências, implantação, backup, acesso, limites, falhas) SHALL atualizá-la no mesmo PR.
- Ela não é a fonte da verdade: se divergir do código, do manifesto, do OpenSpec ou de um ADR, vale o original e a ficha é corrigida.
- Cada seção termina com uma linha `Fontes:` com arquivos deste repositório. Sem endereços IP nem credenciais.
- Verificar com `python3 scripts/verificar-ficha.py docs/FICHA.md` (o CI executa). A verificação não detecta conteúdo desatualizado.
