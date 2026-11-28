# Repository Guidance
- Java 21 / Spring Boot owns business and trust decisions.
- PostgreSQL is authoritative; Flyway owns schema changes.
- Never deserialize untrusted pickle/model objects.
- Dataset version records are immutable; a new upload creates a new version.
- Merkle leaves use SHA-256(0x00 || canonical UTF-8 file record); parents use SHA-256(0x01 || left || right); duplicate odd final node.
- Do not treat a successful signature as artifact approval.
- Do not claim production readiness or tests that have not actually run.
- Never commit credentials or persistent private signing keys.
