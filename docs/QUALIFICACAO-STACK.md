# Qualificação inicial da stack — 02/12/2026

## Ambiente e resultados observados
- Java 25.0.1, Maven 3.10.0, Wrapper 3.3.4 (JAR SHA-256: 4e2fbf6554bc8a4702cdfdd3bef464f423393d784ddbb037216320ce55d5e4e1, conferido). Wrapper reaproveitado do mcp-dev-workspace.
- Spring Boot 4.2.0, Spring AI 2.1.0 BOM e starter Ollama disponíveis no Maven Central (HTTP 200); build real com dependências resolvidas e contexto inicializado.
- Primeiro verify: BUILD SUCCESS, 53,178 s, 1 teste aprovado, 1 teste real ignorado por ausência de opt-in.
- Após atualização da propriedade de modelo (spring.ai.ollama.embedding.model), verify: BUILD SUCCESS, 6,387 s, 1 aprovado, 1 ignorado.
- Recursos pontuais antes da execução: RAM livre 13,66 GiB, disco livre 37,59 GiB; após tentativa de download, RAM livre 11,62 GiB, disco livre 37,16 GiB. Não são picos nem consumo isolado.
- Download qwen3-embedding:0.6b via API Ollama local: timeout de 180 s; modelo não constava em /api/tags na consulta posterior. Não houve teste de embedding real, medição de dimensão ou de GPU sob inferência. Não apagar arquivos parciais nem modelos existentes.
- Avisos de acesso nativo JLine e agente Mockito registrados, sem falha de build.

## Reprodução
Configurar JAVA_HOME para JDK 25 e executar ./mvnw verify (mvnw.cmd no Windows). CI executa sem Ollama real. Para teste real, instalar previamente o modelo autorizado no Ollama local e executar com KE_LIVE_OLLAMA=true; o teste exige vetor de 1.024 dimensões finitas. Aplicação sem servidor HTTP e sem geração de chat; download automático desabilitado. Teste de contrato HTTP usa servidor sintético local e vetor artificial; não equivale a inferência real.

Referência: https://docs.spring.io/spring-ai/reference/api/embeddings/ollama-embeddings.html

Decisão: compatibilidade do build aprovada localmente; qualificação do modelo e KE-M0 pendentes. Nenhuma implantação, mudança em infraestrutura compartilhada ou uso de conteúdo privado no teste.

Terceiro verify: BUILD SUCCESS, 7,639 s; 2 testes aprovados (contexto Spring e contrato HTTP sintético, incluindo modelo enviado e vetor decodificado), 1 teste real ignorado, zero falhas/erros.

Atualização: download retomado e concluído; teste real e limite de contexto aprovados. Evidências em [QUALIFICACAO-EMBEDDINGS.md](QUALIFICACAO-EMBEDDINGS.md).
