package com.nexabank.customer.application.dto.result;

import com.nexabank.customer.domain.model.CustomerStatus;
import java.time.Instant;
import java.util.UUID;

public record CustomerResult(UUID id, String customerNumber, String fullName, CustomerStatus status,
                             Instant createdAt, Instant updatedAt, long version) {}
