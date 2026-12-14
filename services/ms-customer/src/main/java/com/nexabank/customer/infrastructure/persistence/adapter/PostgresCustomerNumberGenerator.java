package com.nexabank.customer.infrastructure.persistence.adapter;

import com.nexabank.customer.application.port.out.CustomerNumberGenerator;
import com.nexabank.customer.application.exception.CustomerNumberExhaustedException;
import com.nexabank.customer.domain.model.CustomerNumber;
import java.sql.SQLException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PostgresCustomerNumberGenerator implements CustomerNumberGenerator {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public CustomerNumber next() {
        Long value;
        try {
            value = jdbcTemplate.queryForObject("SELECT nextval('customer_number_seq')", Long.class);
        } catch (DataAccessException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "2200H".equals(sql.getSQLState())) {
                    throw new CustomerNumberExhaustedException();
                }
            }
            throw ex;
        }
        if (value == null || value < 1 || value > 9_999_999_999L) {
            throw new CustomerNumberExhaustedException();
        }
        return new CustomerNumber(String.format(Locale.ROOT, "CUST-%010d", value));
    }
}
