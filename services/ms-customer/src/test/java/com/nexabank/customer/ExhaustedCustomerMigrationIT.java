package com.nexabank.customer;

import com.nexabank.customer.application.dto.command.RegisterCustomerCommand;
import com.nexabank.customer.application.dto.command.UpdateCustomerCommand;
import com.nexabank.customer.application.exception.CustomerNumberExhaustedException;
import com.nexabank.customer.application.port.in.CustomerUseCases;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class ExhaustedCustomerMigrationIT {
    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    private FluentConfiguration flyway() {
        return Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
    }

    private ConfigurableApplicationContext startApplication() {
        return new SpringApplicationBuilder(CustomerApplication.class).run("--server.port=0",
                "--server.address=127.0.0.1", "--spring.datasource.url=" + postgres.getJdbcUrl(),
                "--spring.datasource.username=" + postgres.getUsername(),
                "--spring.datasource.password=" + postgres.getPassword());
    }

    private String schemaDump(String database) throws Exception {
        var dump = postgres.execInContainer("pg_dump", "--schema-only", "--no-owner", "--no-privileges",
                "-U", postgres.getUsername(), "-d", database);
        assertEquals(0, dump.getExitCode(), dump.getStderr());
        // pg_dump randomizes its psql restrict/unrestrict key on each invocation.
        return dump.getStdout().lines().filter(line -> !line.startsWith("\\restrict ")
                && !line.startsWith("\\unrestrict ")).collect(java.util.stream.Collectors.joining("\n"));
    }

    @Test
    void exhaustedV1CanRestartAndServeExistingCustomers() throws Exception {
        flyway().target("1").load().migrate();
        var id = UUID.randomUUID();
        var script = Files.readString(Path.of("ops/exhausted-v1/upgrade.sql"));
        try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             var statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            assertThrows(SQLException.class, () -> statement.execute(script));
            connection.rollback();
            try (var insert = connection.prepareStatement(
                    "INSERT INTO customers(id, customer_number, full_name, status) VALUES (?, 'CUST-9999999999', 'Synthetic existing', 'ACTIVE')")) {
                insert.setObject(1, id);
                insert.executeUpdate();
            }
            statement.execute(script);
            connection.commit();
            try (var result = statement.executeQuery("SELECT last_value, is_called FROM customer_number_seq")) {
                assertTrue(result.next());
                assertEquals(9999999999L, result.getLong(1));
                assertTrue(result.getBoolean(2));
            }
        }
        assertEquals(1, flyway().target("2").skipExecutingMigrations(true).load().migrate().migrationsExecuted);
        flyway().load().validate();
        assertEquals("2", flyway().load().info().current().getVersion().toString());

        var created = postgres.execInContainer("createdb", "-U", postgres.getUsername(), "ordinary_v2");
        assertEquals(0, created.getExitCode(), created.getStderr());
        String referenceUrl = "jdbc:postgresql://" + postgres.getHost() + ":" + postgres.getMappedPort(5432) + "/ordinary_v2";
        Flyway.configure().dataSource(referenceUrl, postgres.getUsername(), postgres.getPassword())
                .target("2").load().migrate();
        assertEquals(schemaDump("ordinary_v2"), schemaDump(postgres.getDatabaseName()));

        try (var app = startApplication()) {
            var useCases = app.getBean(CustomerUseCases.class);
            assertEquals("Synthetic existing", useCases.getById(id).fullName());
            useCases.update(new UpdateCustomerCommand(id, "Synthetic updated", 0));
            assertThrows(CustomerNumberExhaustedException.class,
                    () -> useCases.register(new RegisterCustomerCommand("Synthetic new")));
        }
        try (var restarted = startApplication()) {
            assertEquals("Synthetic updated", restarted.getBean(CustomerUseCases.class).getById(id).fullName());
        }
    }
}
