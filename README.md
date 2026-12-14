# Nexa Bank — Enterprise AI Assistant

Phase 01 reference service for synthetic customer data. Java 21, Spring Boot 3.5.8, Maven, PostgreSQL 16, Flyway, and Docker are required. The service has no authentication yet and must remain on a local development network.

## Run locally

The current `compose.yaml` contains a MinIO service added for local experiments. PostgreSQL is commented out there; start an existing local PostgreSQL 16 database named `customer_db` and provision its application user separately. Do not reset an existing database. Flyway applies V1 and V2 on service startup.

The original local bootstrap database role may have superuser privileges. Use separate migration and runtime roles before any deployment beyond local development.

```bash
test -f .env || cp .env.example .env
# Set CUSTOMER_DB_PASSWORD and CUSTOMER_DB_USER in .env
set -a; source .env; set +a
mvn clean verify
mvn -f services/ms-customer/pom.xml spring-boot:run
```

In another terminal:

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8081/v3/api-docs
```

Swagger UI: <http://localhost:8081/swagger-ui/index.html>. API base path: `/api/v1/customers`. The database password is read from the environment of the Java process; a `.env` file is not loaded by Spring Boot automatically. VS Code Java debugging can use `envFile: "${workspaceFolder}/.env"`.

## Verify

```bash
mvn clean test     # unit and architecture tests; no Docker required
mvn clean verify   # also runs PostgreSQL Testcontainers integration tests
```

JaCoCo report: `services/ms-customer/target/site/jacoco/index.html`. Integration tests start an isolated PostgreSQL container and do not use the local development database. The current Compose file does not provide PostgreSQL; MinIO is not needed for `ms-customer`.

## Documentation

- [Architecture](docs/architecture.md)
- [Customer service](docs/customer-service.md)
- [API contract](docs/api-contract.md)
- [Database design](docs/data-model.md)
- [Testing](docs/testing.md)
- [Architecture decisions](docs/adr/README.md)
