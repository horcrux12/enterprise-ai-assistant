package com.nexabank.customer;

import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class CustomerMigrationIT {
    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Test
    void v2PreservesExistingRowsAndStartsSequenceAboveExistingNumber() throws Exception {
        Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration").target(MigrationVersion.fromVersion("1"))
                .load().migrate();

        UUID id = UUID.randomUUID();
        try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             var insert = connection.prepareStatement("INSERT INTO customers (id, customer_number, full_name, status, created_at) VALUES (?, ?, ?, ?, ?)") ) {
            insert.setObject(1, id);
            insert.setString(2, "CUST-0000000042");
            insert.setString(3, "Synthetic Existing");
            insert.setString(4, "ACTIVE");
            insert.setObject(5, java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z"));
            insert.executeUpdate();
        }

        Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .locations("classpath:db/migration").load().migrate();

        try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             var query = connection.prepareStatement("SELECT full_name, updated_at = created_at, version FROM customers WHERE id = ?")) {
            query.setObject(1, id);
            try (var rows = query.executeQuery()) {
                assertTrue(rows.next());
                assertEquals("Synthetic Existing", rows.getString(1));
                assertTrue(rows.getBoolean(2));
                assertEquals(0, rows.getLong(3));
            }
            try (var statement = connection.createStatement();
                 var value = statement.executeQuery("SELECT nextval('customer_number_seq')")) {
                assertTrue(value.next());
                assertEquals(43, value.getLong(1));
            }
        }
    }
}
