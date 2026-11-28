# TRUSTMESH AI — Implementation Plan

## Repository inspection
The execution environment contained no existing project repository or user source files; only the supplied master development prompt was present. A new project directory was created without overwriting existing work.

## Delivery strategy
1. Establish a monorepo with Java/Spring Boot as the business API, React as the console, Python as an isolated AI utility, and PostgreSQL migrations.
2. Deliver a working cryptographic dataset vertical slice first: organization and dataset registration, ZIP ingestion, per-file SHA-256, deterministic Merkle root, immutable version metadata, and verification.
3. Add model artifact registration and Ed25519 signing primitives with an explicitly development-only ephemeral key provider.
4. Add the responsive console, health indicators, and API client.
5. Add local Compose configuration and operational documentation.
6. Add unit tests for Merkle behavior and AI utility health.

## Implemented in this delivery
- Monorepo scaffolding, Spring Boot API, Flyway initial migration, dataset upload and verification, model upload/signing primitives.
- React dashboard shell and dataset workflow.
- FastAPI image utility.
- Docker Compose and documentation.

## Known gaps / next milestones
- Identity, secure login, Argon2id, EdDSA JWT, refresh rotation, session revocation and complete permission-based RBAC.
- Enforced tenant isolation at persistence, storage, event, graph and retrieval layers.
- RustFS integration and multipart/presigned object transfer.
- Kafka transactional outbox, retry/DLQ and idempotent projections.
- Neo4j provenance projection/reconciliation.
- Inference agent certificate lifecycle, mTLS and ingestion.
- Risk correlation, incident lifecycle, append-only hash-chain audit and signed checkpoints.
- Ollama + pgvector evidence-grounded copilot.
- Full attack simulation suite, Playwright E2E, Testcontainers, security tests and performance benchmarks.

## Environment verification
The authoring runtime had Java 21, Node 22, and Python 3.13. Docker and Maven executables were inaccessible (`Permission denied`), and network access was unavailable in the Python execution environment. Therefore dependency resolution, container startup, and integration tests could not be executed here. No unrun test is represented as passing.
