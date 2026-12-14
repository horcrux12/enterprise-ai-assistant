package com.nexabank.customer.infrastructure;

import com.nexabank.customer.application.exception.CustomerNumberExhaustedException;
import com.nexabank.customer.infrastructure.persistence.adapter.PostgresCustomerNumberGenerator;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostgresCustomerNumberGeneratorTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final PostgresCustomerNumberGenerator generator = new PostgresCustomerNumberGenerator(jdbc);

    @Test
    void formatsSequenceValueDeterministically() {
        when(jdbc.queryForObject("SELECT nextval('customer_number_seq')", Long.class)).thenReturn(42L);
        assertEquals("CUST-0000000042", generator.next().value());
    }

    @Test
    void translatesSequenceLimit() {
        when(jdbc.queryForObject("SELECT nextval('customer_number_seq')", Long.class))
                .thenThrow(new DataAccessResourceFailureException("limit", new SQLException("limit", "2200H")));
        assertThrows(CustomerNumberExhaustedException.class, generator::next);
    }
}
