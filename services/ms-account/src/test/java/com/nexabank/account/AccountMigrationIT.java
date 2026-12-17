package com.nexabank.account;

import java.sql.DriverManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AccountApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = "ACCOUNT_DB_PASSWORD=isolated-test-only")
class AccountMigrationIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;

    @Test
    void flywayMigratesIsolatedAccountSchemaWithNoCrossServiceForeignKeys() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
             var statement = connection.createStatement()) {
            try (var tables = statement.executeQuery(
                    "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'accounts'")) {
                assertTrue(tables.next());
                assertEquals(1, tables.getInt(1));
            }
            try (var fks = statement.executeQuery(
                    "SELECT count(*) FROM information_schema.table_constraints WHERE table_schema = 'public' AND constraint_type = 'FOREIGN KEY'")) {
                assertTrue(fks.next());
                assertEquals(0, fks.getInt(1));
            }
            try (var seq = statement.executeQuery("SELECT nextval('account_number_seq')")) {
                assertTrue(seq.next());
                assertEquals(1L, seq.getLong(1));
            }
            try (var idx = statement.executeQuery(
                    "SELECT count(*) FROM pg_indexes WHERE schemaname = 'public' AND tablename = 'accounts' AND indexname = 'accounts_customer_opened_id_idx'")) {
                assertTrue(idx.next());
                assertEquals(1, idx.getInt(1));
            }
        }
    }
}
