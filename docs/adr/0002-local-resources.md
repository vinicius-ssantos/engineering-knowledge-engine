# ADR 0002 — Local resource strategy

Status: Proposed

Use native Ollama with qwen3-embedding:0.6b first; evaluate 4B only if justified. PostgreSQL + pgvector (1024 dimensions), full-text search, RRF, Flyway, JGit, Testcontainers. Prefer Java 25 aligned with platform; verify installed JDK and compatible stable Spring Boot/Spring AI BOM before implementation. Start with 1 worker, 4 GiB incremental host RAM budget and measured VRAM. Pause ingestion under pressure. Never prune shared Docker resources automatically. No generative model required.
