# ADR 0001 — Knowledge service boundary

Status: Proposed

Use a separate Java/Spring AI retrieval service behind existing Repo Research MCP. Existing Gateway remains identity and authorization boundary; retrieval independently enforces authorized corpus scope. Git and deterministic policy remain authoritative. No new public endpoint, write authority, or automatic deployment. Compare lexical, vector and hybrid retrieval before adopting embeddings permanently. Reject stale, revoked and unauthorized sources. No raw secrets or arbitrary workspace crawl. No LLM-generated policy decisions.
