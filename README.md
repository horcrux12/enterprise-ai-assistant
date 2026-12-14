# Nexa Bank — Enterprise AI Assistant
Phase 01 starter, local development only. Requires Java 21, Maven, Docker Compose and Bash.

```bash
cp .env.example .env
# edit .env and set a local password
set -a; source .env; set +a
docker compose up -d --wait
mvn -pl services/ms-customer -am verify
mvn -f services/ms-customer/pom.xml spring-boot:run
```
In another terminal: `curl http://localhost:8081/actuator/health`.
Expected status UP. Flyway creates customers table. No customer API or authentication yet; do not expose publicly. Stop with `docker compose down` (keeps data). The local bootstrap database user is a PostgreSQL superuser; replace with separate migration and runtime roles before deployment. Versions are baseline choices, not verified latest releases. Build and runtime not verified here.
