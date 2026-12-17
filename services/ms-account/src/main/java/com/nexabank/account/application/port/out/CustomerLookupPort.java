package com.nexabank.account.application.port.out;

import java.util.UUID;

public interface CustomerLookupPort {
    boolean exists(UUID customerId);
}
