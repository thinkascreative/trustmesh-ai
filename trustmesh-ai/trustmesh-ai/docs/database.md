# Database

Flyway migration `V1__initial_schema.sql` creates the initial identity, dataset, model, and audit tables. UUID identifiers and timestamptz timestamps are used. Dataset version file manifests are stored as JSONB for the MVP, with indexed relational dataset/version records. The production target should normalize file records, add organization-scoped composite constraints, append-only audit permissions, outbox records, and the remaining schemas described in the master specification.
