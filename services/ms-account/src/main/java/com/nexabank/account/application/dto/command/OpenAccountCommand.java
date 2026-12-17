package com.nexabank.account.application.dto.command;

import java.util.UUID;

public record OpenAccountCommand(UUID customerId, String currency) {}
