# Testing

`mvn clean test` runs JUnit domain, application, and ArchUnit tests without Docker. `mvn clean verify` also runs `*IT` tests through Failsafe. Integration tests use Testcontainers PostgreSQL 16 with `@ServiceConnection`; they do not connect to the local development database. Test records contain synthetic names only.

The integration suite checks Flyway startup, HTTP registration and retrieval, pagination, validation, status transitions, duplicate number constraints, concurrent registration, concurrent update conflict detection, and transaction rollback. Parallel tasks use a latch and bounded waits rather than sleeps.

JaCoCo combines unit and integration execution data into `services/ms-customer/target/site/jacoco/index.html` after `verify`. Coverage targets are domain 90%, application 85%, and overall 80%. Review missing business paths instead of adding getter-only tests.

If Docker is unavailable, run `mvn clean test` first; `mvn clean verify` requires Docker to start PostgreSQL and Testcontainers' cleanup container. Testcontainers cleans up its own temporary containers when Maven exits. Do not point tests at an existing customer database or remove existing volumes.
