package com.nexabank.customer.application.dto.command;

import java.util.UUID;

public record UpdateCustomerCommand(UUID id, String fullName, long expectedVersion) {}
