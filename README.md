# Nexa Bank — Enterprise AI Assistant

Phase 01–02 banking core services for synthetic customer, account, and transaction data. Java 21, Spring Boot 3.5.8, Maven, PostgreSQL 16, Flyway, and Docker are required. Authentication is not yet implemented; all services bind to loopback (`127.0.0.1`) and must remain on a local development network.

## Services

| Service | Port | Database | Swagger UI |
|---|---:|---|---|
| `ms-customer` | `8081` | `customer_db` (`localhost:5432`) | <http://localhost:8081/swagger-ui/index.html> |
| `ms-account` | `8082` | `account_db` (`localhost:5433`) | <http://localhost:8082/swagger-ui/index.html> |
| `ms-transaction` | `8083` | `transaction_db` (`localhost:5434`) | <http://localhost:8083/swagger-ui/index.html> |

## Run locally

`compose.yaml` provides MinIO by default and an opt-in `banking-db` profile (`postgres-account` on `127.0.0.1:5433`, `postgres-transaction` on `127.0.0.1:5434`) with isolated non-superuser runtime roles (`account_app`, `transaction_app`). Keep your existing local `customer_db` on `127.0.0.1:5432` without resetting it.

```bash
test -f .env || cp .env.example .env
# Populate credentials in .env before running
set -a; source .env; set +a
docker compose --profile banking-db up -d
mvn clean verify
mvn -f services/ms-customer/pom.xml spring-boot:run
mvn -f services/ms-account/pom.xml spring-boot:run
mvn -f services/ms-transaction/pom.xml spring-boot:run
```

For synthetic data seeding (enabled only with `--spring.profiles.active=local-fixture` on `ms-transaction`), see [Synthetic dataset generator](tools/synthetic-data/README.md).

In another terminal:

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8081/v3/api-docs
curl http://localhost:8082/v3/api-docs
curl http://localhost:8083/v3/api-docs
```

## Verify

```bash
mvn clean test     # unit and architecture tests; no Docker required
mvn clean verify   # also runs PostgreSQL Testcontainers integration tests across all modules
python3 -m unittest discover -s tools/synthetic-data -v
```

JaCoCo reports are generated after `verify` under `services/<module>/target/site/jacoco/index.html`. Integration tests start isolated PostgreSQL 16 Testcontainers and do not touch local development databases.

## Documentation

- [Architecture](docs/architecture.md)
- [Customer service](docs/customer-service.md)
- [API contract](docs/api-contract.md)
- [Database design](docs/data-model.md)
- [Testing](docs/testing.md)
- [Architecture decisions](docs/adr/README.md)
- [Synthetic dataset generator](tools/synthetic-data/README.md)
