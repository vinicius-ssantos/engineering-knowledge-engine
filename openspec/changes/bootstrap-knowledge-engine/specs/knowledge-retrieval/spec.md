## ADDED Requirements

### Requirement: Scoped retrieval
The service SHALL deny retrieval outside the authenticated caller's authorized repository scope.

#### Scenario: Unauthorized repository
- **WHEN** a query requests an unauthorized repository
- **THEN** no content or existence metadata from that repository is returned.

### Requirement: Verifiable provenance
Every returned chunk SHALL identify repository, immutable commit, path and line range.

#### Scenario: Stale snapshot
- **WHEN** a source is revoked or its freshness cannot be verified
- **THEN** retrieval excludes that source.

### Requirement: Bounded operation
The service SHALL enforce query, output and indexing resource limits.

#### Scenario: Resource pressure
- **WHEN** indexing exceeds its configured resource threshold
- **THEN** ingestion pauses without disrupting existing services.
