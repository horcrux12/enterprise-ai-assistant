package com.nexabank.transaction.application.port.out;

import com.nexabank.transaction.application.dto.result.AccountSnapshot;
import java.util.Optional;
import java.util.UUID;

public interface AccountLookupPort {
    Optional<AccountSnapshot> findById(UUID accountId);
}
