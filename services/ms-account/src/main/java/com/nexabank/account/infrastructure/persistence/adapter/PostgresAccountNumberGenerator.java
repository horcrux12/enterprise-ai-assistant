package com.nexabank.account.infrastructure.persistence.adapter;

import com.nexabank.account.application.exception.AccountNumberExhaustedException;
import com.nexabank.account.application.port.out.AccountNumberGenerator;
import com.nexabank.account.domain.model.AccountNumber;
import java.sql.SQLException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PostgresAccountNumberGenerator implements AccountNumberGenerator {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public AccountNumber next() {
        Long value;
        try {
            value = jdbcTemplate.queryForObject("SELECT nextval('account_number_seq')", Long.class);
        } catch (DataAccessException ex) {
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "2200H".equals(sql.getSQLState())) {
                    throw new AccountNumberExhaustedException();
                }
            }
            throw ex;
        }
        if (value == null || value < 1 || value > 9_999_999_999L) {
            throw new AccountNumberExhaustedException();
        }
        return new AccountNumber(String.format(Locale.ROOT, "ACCT-%010d", value));
    }
}
