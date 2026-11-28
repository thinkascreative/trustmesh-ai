CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE SCHEMA IF NOT EXISTS identity;
CREATE SCHEMA IF NOT EXISTS dataset;
CREATE SCHEMA IF NOT EXISTS model;
CREATE SCHEMA IF NOT EXISTS audit;
CREATE TABLE identity.organizations (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), name VARCHAR(160) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE dataset.datasets (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), organization_id UUID NOT NULL REFERENCES identity.organizations(id),
 name VARCHAR(200) NOT NULL, description TEXT, created_by VARCHAR(160) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_datasets_org ON dataset.datasets(organization_id, created_at DESC);
CREATE TABLE dataset.dataset_versions (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), organization_id UUID NOT NULL REFERENCES identity.organizations(id),
 dataset_id UUID NOT NULL REFERENCES dataset.datasets(id), version_number INTEGER NOT NULL,
 merkle_root CHAR(64) NOT NULL, algorithm_version VARCHAR(32) NOT NULL,
 file_count INTEGER NOT NULL, total_bytes BIGINT NOT NULL, manifest JSONB NOT NULL,
 created_by VARCHAR(160) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
 UNIQUE(dataset_id, version_number)
);
CREATE INDEX idx_dataset_versions_org ON dataset.dataset_versions(organization_id, dataset_id);
CREATE TABLE model.models (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), organization_id UUID NOT NULL REFERENCES identity.organizations(id),
 name VARCHAR(200) NOT NULL, created_by VARCHAR(160) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE model.model_versions (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), organization_id UUID NOT NULL REFERENCES identity.organizations(id),
 model_id UUID NOT NULL REFERENCES model.models(id), version_number INTEGER NOT NULL,
 format VARCHAR(20) NOT NULL, sha256 CHAR(64) NOT NULL, file_name VARCHAR(255) NOT NULL,
 signature TEXT, signing_key_id VARCHAR(100), created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
 UNIQUE(model_id, version_number)
);
CREATE TABLE audit.audit_events (
 id UUID PRIMARY KEY DEFAULT gen_random_uuid(), organization_id UUID NOT NULL REFERENCES identity.organizations(id),
 sequence_number BIGINT NOT NULL, actor_id VARCHAR(160) NOT NULL, action VARCHAR(120) NOT NULL,
 resource_type VARCHAR(80) NOT NULL, resource_id UUID, event_data JSONB NOT NULL,
 occurred_at TIMESTAMPTZ NOT NULL DEFAULT now(), previous_hash CHAR(64), current_hash CHAR(64),
 UNIQUE(organization_id, sequence_number)
);
