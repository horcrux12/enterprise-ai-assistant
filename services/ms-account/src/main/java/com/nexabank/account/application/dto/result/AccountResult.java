package com.nexabank.account.application.dto.result;

import com.nexabank.account.domain.model.AccountStatus;
import java.time.Instant;
import java.util.UUID;

public record AccountResult(UUID id, String accountNumber, UUID customerId, String currency,
                            AccountStatus status, Instant openedAt, Instant updatedAt, long version) {}
