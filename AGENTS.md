# Orientações aos agentes

Idioma da documentação, ADRs, especificações, issues e relatórios: português brasileiro. Identificadores, APIs e comandos permanecem no idioma técnico original.

A execução é autônoma por IA: não introduzir aprovação humana, revisão humana obrigatória, espera manual, CODEOWNERS obrigatório ou environments com revisores humanos. A qualificação é baseada em testes reproduzíveis, validações OpenSpec, evidências ligadas ao SHA, revisão automatizada e decisão determinística. Falhas técnicas bloqueiam avanço; não fabricar evidências nem contornar controles de acesso externos. Não ampliar permissões, alterar serviços compartilhados, indexar segredos ou publicar conteúdo privado sem autorização. Não integrar à produção antes de qualificação.

OpenSpec define requisitos funcionais. ADRs propostas não são decisões qualificadas. Trabalhar por branch e PR, validar o SHA efetivo, registrar resultados e manter rastreabilidade. A ausência de proteção remota não equivale a autorização para ignorar gates técnicos.
