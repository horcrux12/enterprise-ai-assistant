package com.nexabank.customer.application.dto.command;

import java.util.UUID;

public record ChangeCustomerStatusCommand(UUID id, long expectedVersion) {}
