# Deployment

The Compose stack starts PostgreSQL, Spring Boot, React/Nginx, and the Python utility service. PostgreSQL is on an internal Compose network and has no host port mapping. For a production deployment, put all public traffic behind a hardened TLS Nginx boundary, remove direct API/AI host port mappings, add secrets management, mTLS, network policies, resource limits, backups, monitoring and vulnerability scanning.

The requested full infrastructure stack (RustFS, Kafka, Valkey, Neo4j, Ollama, Prometheus/Grafana) is not yet wired into this MVP Compose file.
