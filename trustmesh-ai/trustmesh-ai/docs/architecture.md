# Architecture

The system is a Java-centric modular monolith. The Spring Boot API owns dataset/model business rules and cryptographic trust decisions. PostgreSQL is authoritative and Flyway-managed. The Python FastAPI process is an optional specialist utility and cannot approve or sign artifacts. React is a presentation client.

Current vertical slice:
- Dataset registration -> ZIP upload -> safe extraction -> file SHA-256 -> canonical manifest -> Merkle root -> verification report.
- Model registry -> ONNX/Safetensors upload -> SHA-256 -> Ed25519 development signature.

Trust boundaries:
- Uploaded ZIP paths are normalized and checked before writing.
- Symlink entries are rejected.
- Archive entry count and expanded bytes are bounded.
- Untrusted pickle files are not supported.
- Organization header is only a local development scope selector; authentication and complete tenant enforcement are not yet implemented.
\nThe current dataset ingestion computes fingerprints but does not yet persist original file bytes to RustFS. Verification therefore checks the persisted manifest against its persisted Merkle root; it is not yet a re-read/re-hash of stored artifacts. ZIP symlink metadata rejection and content-addressed object storage are required before production use.\n