package com.nexabank.transaction.application.dto.result;

import java.util.UUID;

public record AccountSnapshot(UUID id, UUID customerId, String currency, String status) {}
