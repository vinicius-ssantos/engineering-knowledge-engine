# define-product-contract Specification

## Purpose
Define the versioned product contract, trusted source identity, authorization boundaries, qualification policy and reversible operation for KE-M11.

## Requirements

### Requirement: KE-C01 Contrato de produto e fronteiras
O KE SHALL fornecer recuperação de conhecimento verificável, sem autoridade de execução, autorização ou merge. O contrato versionado SHALL definir escopo, limites, estados e responsabilidades.

#### Scenario: Consumo por agente
- **WHEN** um agente autorizado solicita contexto
- **THEN** o contrato delimita evidências e preserva autoridades Git, Gateway, AES, Runtime e Git Authority.

### Requirement: KE-C02 Identidade imutável de fonte
O KE SHALL identificar fontes por repositório canônico, Git SHA exato, geração, caminho, intervalo de linhas, hash de conteúdo e versão de modelo e transformação.

#### Scenario: Caminho em revisões distintas
- **WHEN** o mesmo arquivo existe em duas revisões
- **THEN** somente a revisão e geração autorizadas podem compor os resultados.

### Requirement: KE-C03 Autorização fail-closed
O KE SHALL verificar a identidade autenticada e escopo no servidor antes da recuperação e novamente antes da saída, incluindo revogação. Dados do corpo não conferem autoridade.

#### Scenario: Identidade ou escopo forjado
- **WHEN** a credencial ou escopo confiável está ausente, inválido ou revogado
- **THEN** negar sem conteúdo, cache ou fallback que contorne a negação.

### Requirement: KE-C04 Contrato limitado de recuperação
O endpoint interno versionado SHALL validar parâmetros, limitar resposta serializada, preservar ranking por trecho, procedência, estados explícitos e conteúdo tratado como não confiável.

#### Scenario: Geração desatualizada ou serviço indisponível
- **WHEN** o snapshot não é verificável ou uma dependência falha
- **THEN** retornar STALE ou UNAVAILABLE sem conteúdo e permitir somente fallback primário independente autorizado.

### Requirement: KE-C05 Qualificação por política versionada
A qualificação SHALL usar política pré-registrada e manifesto com evidência no SHA exato, métricas finitas por estratégia, critérios de segurança e testes reais quando exigidos. Evidência histórica não equivale a execução atual.

#### Scenario: Evidência ausente
- **WHEN** artefato, teste real ou resultado obrigatório está ausente
- **THEN** registrar BLOCKED ou NOT_TESTED, nunca GO, preservando histórico.

### Requirement: KE-C06 Operação reversível e autônoma
O KE SHALL operar opt-in com diagnóstico, limites, rollback seguro e decisões, edição e revisão automatizadas por IA autorizada, sem aprovação humana obrigatória.

#### Scenario: Falha de qualificação
- **WHEN** uma mudança não satisfaz gates técnicos ou autorização
- **THEN** bloquear o escopo afetado, manter rollback sem restaurar acesso inseguro e avançar trabalho independente autorizado.
