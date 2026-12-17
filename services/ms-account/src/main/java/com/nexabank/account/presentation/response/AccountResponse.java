package com.nexabank.account.presentation.response;

import com.nexabank.account.domain.model.AccountStatus;
import java.time.Instant;
import java.util.UUID;

public record AccountResponse(UUID id, String accountNumber, UUID customerId, String currency,
                              AccountStatus status, Instant openedAt, Instant updatedAt, long version) {}
