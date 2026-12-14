package com.nexabank.customer.presentation.response;

import com.nexabank.customer.domain.model.CustomerStatus;
import java.time.Instant;
import java.util.UUID;

public record CustomerResponse(UUID id, String customerNumber, String fullName, CustomerStatus status,
                               Instant createdAt, Instant updatedAt, long version) {}
