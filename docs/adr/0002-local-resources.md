# ADR 0002 — Estratégia de recursos locais

Estado: Proposta.

Ollama nativo com qwen3-embedding:0.6b inicialmente; 4B somente se justificado. PostgreSQL + pgvector (1.024 dimensões propostas), busca textual, RRF, Flyway, JGit e Testcontainers. Java 25 alinhado à plataforma. Spring Boot 4.2.0 e Spring AI 2.1.0 como candidatos GA, conforme anúncio oficial de 20/11/2026: https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now/. Confirmar BOM por build e dimensões por execução. Um worker, orçamento adicional de 4 GiB de RAM, VRAM medida. Pausar ingestão sob pressão. Nunca limpar Docker compartilhado automaticamente. Sem LLM generativo obrigatório.
