package com.nexabank.transaction.application.port.out;

import com.nexabank.transaction.application.dto.result.AccountSnapshot;

public interface AccountAccessPolicy {
    void checkReadAccess(AccountSnapshot account);
}
