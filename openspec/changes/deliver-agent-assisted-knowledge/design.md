# Design — KE-M18

## Decisão candidata
Preservar núcleo Java/Spring AI. Consumidores consultam API/MCP; inferência direta usa porta de modelos; análise com ferramentas é delegada ao runtime existente. Não criar segundo executor. Contrato e arquitetura detalhados em docs/estrategia/KE-M18-agent-assisted-knowledge.md.

## Dependências
deliver-context-compiler para fechamento; artefatos de grafo/impacto/memória conforme casos escolhidos. #33/#35/#49/#56/#87/#123 são evidências, não bloqueio global. M18 não bloqueia M17.

## Alternativas
RAG e regras; inferência direta; Codex SDK; App Server como alternativa; Claude Agent SDK; ACP se qualificado. Fixar versões/licenças e comparar por ablação. Nenhum fornecedor obrigatório.

## Segurança, execução e rollback
Identidade externa, escopo por revisão, read-only efetivo, isolamento, ferramentas permitidas, egress e orçamento antes do despacho; resultado candidato com procedência; verificação e revogação antes da promoção. Limites globais, dedup, prevenção de loops, cancelamento e telemetria. Desativar por flag sem perder recuperação convencional. Revisão por IA autorizada com evidência SHA, sem gates humanos obrigatórios. Nenhuma chamada real sem admissão.
