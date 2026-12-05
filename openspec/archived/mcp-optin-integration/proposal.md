## Why
Com a API de contexto qualificada (KE-M3), o motor de conhecimento pode ser oferecido como fonte adicional para agentes via MCP, mas sem criar superfície pública nova nem substituir o fetch GitHub existente — a integração deve ser estritamente opt-in e com fallback garantido.

## What Changes
- Integrar o motor de conhecimento como fonte adicional através do Repo Research MCP e do Gateway existentes, reaproveitando contratos já publicados.
- Garantir que a integração é opt-in por consumidor/agente, nunca habilitada por padrão.
- Preservar o fetch GitHub existente como caminho primário; o motor de conhecimento é complementar, nunca substituto.
- Implementar fallback: se o motor de conhecimento estiver indisponível ou não qualificado, o consumidor continua operando pelos caminhos existentes sem degradação perceptível.
- Preservar autorização ponta a ponta herdada da API de contexto (KE-M3); a integração não amplia nenhum escopo de acesso.

## Impact
Depende da qualificação de KE-M3 (API de contexto com autorização e testes negativos aprovados). Sem produção até qualificação completa de KE-M5 (decisão GO/NO-GO). Não há nova superfície pública: toda exposição ocorre dentro dos servidores Gateway/Repo Research MCP já existentes e já qualificados para esse fim.
