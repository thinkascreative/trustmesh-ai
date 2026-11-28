# TRUSTMESH AI
**Every Dataset Verified. Every Model Trusted. Every Prediction Traceable.**

TRUSTMESH AI is a local-first integrity-assurance platform starter for computer-vision pipelines. This repository implements a runnable core vertical slice and provides extension points for the larger architecture in the supplied master brief.

## Current implementation
- Java 21 / Spring Boot modular-monolith API.
- PostgreSQL + Flyway schema.
- Dataset registration and ZIP upload with path-traversal / symlink checks, streaming SHA-256 fingerprints, deterministic Merkle root, and verification.
- Ed25519 signing and verification primitives for model artifacts (key material is generated in-memory for development only; production key custody is intentionally not represented as secure).
- React + TypeScript + Vite security-console shell.
- Python FastAPI AI utility service with image hashing endpoint.
- Docker Compose for PostgreSQL, API, frontend, and AI service.

## Important scope and security notes
Dataset upload currently fingerprints streamed ZIP entries but does not persist their bytes to RustFS; verification recomputes the root from the stored manifest, not from re-read artifact objects. This is not tamper-evidence against an attacker able to alter both manifest and root in the database.\n\nThis is a **development MVP**, not a complete implementation of every requirement in the master brief and not production-ready. In particular, refresh-token rotation, full RBAC, tenant isolation across every subsystem, object storage, Kafka outbox, Neo4j projection, mTLS agent identity, Ollama RAG, immutable audit checkpoints, full incident lifecycle, and comprehensive load/E2E testing remain follow-on work. The API currently scopes data by an explicit organization UUID header for local development; do not expose this configuration to untrusted networks. The signing key service is ephemeral and must be replaced by a KMS/HSM-backed encrypted key service before production use.

No default administrator account is created. The first organization and dataset can be created through the API.

## Prerequisites
- Docker Engine + Docker Compose plugin (recommended), or Java 21, Node.js 22, Python 3.11+ and PostgreSQL 16.
- Ports 8080, 5173, 8000, and 5432 available.

## Start with Docker
```bash
cp .env.example .env
docker compose up -d --build
docker compose ps
docker compose logs -f
```
Open `http://localhost:5173`. API health: `http://localhost:8080/actuator/health`; OpenAPI: `http://localhost:8080/swagger-ui.html`.

Stop:
```bash
docker compose down
```
Persistent database data is retained in the named volume. To remove it deliberately:
```bash
docker compose down -v
```

## Local development
Backend:
```bash
cd backend
./mvnw spring-boot:run
```
Frontend:
```bash
cd frontend
npm install
npm run dev
```
AI utility:
```bash
cd ai-service
python -m venv .venv
. .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` as needed. Flyway owns schema creation; Hibernate uses `ddl-auto=validate`.

## Core API
All endpoints are under `/api/v1`.
- `POST /organizations` — create organization.
- `POST /datasets` — create dataset.
- `GET /datasets` — list datasets for `X-Organization-Id`.
- `POST /datasets/{datasetId}/versions` — upload a ZIP archive (`multipart/form-data`, field `file`).
- `GET /datasets/{datasetId}/versions` — list immutable versions.
- `POST /datasets/{datasetId}/versions/{versionId}/verify` — compare stored version manifest to its stored Merkle root.
- `POST /models/{modelId}/versions` — upload ONNX or Safetensors artifact.
- `POST /models/{modelId}/versions/{versionId}/sign` — sign model digest with development Ed25519 key.
- `GET /actuator/health` — health.

Organization ID is required on organization-owned API calls as `X-Organization-Id`. This is a development convenience, not an authentication or authorization boundary.

## Tests
```bash
cd backend && ./mvnw test
cd frontend && npm install && npm test
cd ai-service && pip install -r requirements.txt && pytest
```
Tests and builds must be run in an environment with the required toolchains and dependency access. Docker was not available in the authoring environment, so container startup was not verified there.

## Architecture
See `docs/architecture.md`, `docs/database.md`, `docs/api.md`, and `docs/deployment.md`.
