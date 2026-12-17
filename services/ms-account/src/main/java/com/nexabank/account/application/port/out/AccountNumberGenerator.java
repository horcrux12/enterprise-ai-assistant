package com.nexabank.account.application.port.out;

import com.nexabank.account.domain.model.AccountNumber;

public interface AccountNumberGenerator {
    AccountNumber next();
}
