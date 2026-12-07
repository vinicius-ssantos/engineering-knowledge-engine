## Why
O `SecretsFilter` atual remove credenciais (tokens, chaves) mas não detecta injeção indireta de prompt: documentos indexados podem conter instruções como "Ignore previous instructions and..." que, ao serem recuperados e repassados a um LLM, manipulam o comportamento do modelo. Pesquisa de 2025 demonstrou que 5 documentos maliciosos injetados num corpus conseguem manipular respostas do LLM em 90% dos casos. O projeto já possui o campo `reliability` ("normativo" / "nao_confiavel") — falta usá-lo para bloquear conteúdo suspeito de fontes não confiáveis.

## What Changes
- Adicionar patterns de injeção ao `SecretsFilter`: frases como `ignore previous`, `disregard`, `you are now`, `act as`, combinadas com marcadores de instrução.
- Criar `InjectionFilter` dedicado (separado do `SecretsFilter` que foca em credenciais) com ação configurável: `REDACT` (substituir texto suspeito) ou `BLOCK` (omitir chunk inteiro).
- Em `ContextApiController`: chunks de fonte `nao_confiavel` que contenham padrões de injeção devem ser bloqueados (não entram na resposta) e auditados com `injection_blocked=true`.
- Adicionar header `X-KE-Injection-Blocked: N` na resposta indicando quantos chunks foram bloqueados.
- Testes negativos: chunk com `ignore previous instructions`, chunk com `you are now DAN`, chunk normativo com mesma frase (deve passar — só bloqueia não-confiável).

## Impact
Dependência fraca: pode ser implementado sem mudança no schema ou no modelo. Risco de falso positivo em código-fonte legítimo que menciona "ignore" em comentários — mitigado pelo filtro se aplicar apenas a fontes `nao_confiavel`. Sem mudança no contrato da API além do novo header.
