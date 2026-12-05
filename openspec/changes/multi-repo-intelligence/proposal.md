## Why
Caso KE-M5 decida GO, pode haver valor em expandir condicionalmente o escopo do motor de conhecimento além de documentação — código, issues, PRs e relações estruturais entre repositórios. Essa expansão não é automática e exige seu próprio modelo de ameaças e evidência de valor.

## What Changes
- Definir escopo específico da expansão (quais tipos de conteúdo: código, issues, PRs, relações estruturais) e o que permanece fora do escopo.
- Produzir modelo de ameaças específico para os novos tipos de conteúdo (ex.: código executável, issues/PRs com dados potencialmente sensíveis ou não confiáveis).
- Produzir evidência de valor incremental (a expansão melhora recall/sucesso de tarefas multirrepositório de forma mensurável) antes de qualquer implementação.
- Avaliar atualidade (staleness) e custo de recursos da indexação adicional.
- Manter a expansão condicional: nenhuma adoção automática sem decisão positiva explícita.

## Impact
Depende de decisão positiva (GO) de KE-M5, que por sua vez depende de toda a cadeia KE-M1→KE-M4 estar qualificada. Esta change permanece bloqueada em nível de proposta até que KE-M5 produza uma decisão GO registrada e verificável; enquanto isso, nenhuma tarefa de implementação deve avançar.
