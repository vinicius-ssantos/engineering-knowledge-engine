## ADDED Requirements

### Requirement: Identidade e escopo verificados
A API MUST obter identidade e escopo de uma fonte de autorização verificada no servidor, e MUST negar a recuperação quando ela estiver ausente, falhar ou não autorizar o repositório.

#### Scenario: Cliente declara escopo arbitrário
- **WHEN** uma requisição declara um repositório fora do escopo verificado
- **THEN** a API retorna 403 sem chamar a recuperação e sem retornar conteúdo.

#### Scenario: Provedor indisponível
- **WHEN** a autorização não pode ser verificada
- **THEN** a API nega a consulta sem retornar conteúdo parcial.

### Requirement: Classificação independente do cliente
A classificação normativa MUST ser determinada por política confiável do servidor, nunca por `normativeRepos` no corpo.

#### Scenario: Cliente tenta promover fonte não confiável
- **WHEN** o cliente declara como normativa uma fonte não classificada pelo servidor
- **THEN** a fonte permanece não confiável e o filtro de injeção continua aplicado.

### Requirement: Limite do corpo serializado
A API MUST aplicar o limite de egress ao corpo JSON completo em UTF-8, incluindo metadados e escapes, sem enviar uma resposta parcial inválida.

#### Scenario: Metadados ou escapes excedem o limite
- **WHEN** a resposta serializada excede o orçamento configurado, ainda que a soma dos textos dos chunks esteja dentro do orçamento
- **THEN** a API reduz ou rejeita a resposta e o corpo enviado não excede o limite.

### Requirement: Auditoria sem campos não confiáveis em texto
A auditoria MUST identificar consulta, principal, escopo e repositório por hashes, sem gravar seus valores em texto. Caminhos de resultados bloqueados e mensagens de exceção também MUST NOT ser registrados em texto.

#### Scenario: Repositório contém quebra de linha ou segredo
- **WHEN** o cliente fornece um repositório com dados sensíveis ou caracteres de controle
- **THEN** a auditoria registra somente seu hash e não permite forjar outra linha de log.

### Requirement: Parâmetros RRF válidos
A API MUST rejeitar `kRrf` negativo antes de consultar o mecanismo de recuperação. O cálculo de RRF MUST evitar estouro inteiro para todos os valores inteiros não negativos aceitos.

#### Scenario: Cliente solicita k negativo
- **WHEN** uma requisição autorizada fornece `kRrf` negativo
- **THEN** a API retorna HTTP 400 sem executar a busca.
