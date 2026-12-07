# Sonda sintética local — 07/12/2026

- Commit avaliado: `b2f3012c853d2449ce802d5dfccd78a281ea0b68`; árvore limpa no início da execução.
- JDK: Oracle 21.0.9; Ollama 0.30.10; modelo instalado `qwen3-embedding:0.6b`.
- Serviço: processo Ollama isolado em loopback, porta 12437; processo encerrado após o teste. Nenhum download de modelo foi solicitado.
- Comando: `KE_LIVE_OLLAMA=true`, `SPRING_AI_OLLAMA_BASE_URL=http://127.0.0.1:12437`, `mvnw -Dtest=KnowledgeApplicationTest test`.
- Entrada: consulta sintética de arquitetura de software; nenhum corpus privado foi enviado.
- Resultado: 2 testes executados, 0 falhas, 0 ignorados; vetor com 1024 valores finitos e norma informada 1,00000.

Esta sonda verifica apenas o contrato básico de embedding naquele commit. Não prova a identidade do digest carregado, recall, latência sob carga, isolamento do host, consumo incremental de recursos ou revisão independente. Não altera a decisão KE-M0, que permanece NO_GO.
