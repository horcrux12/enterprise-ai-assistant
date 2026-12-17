package com.nexabank.account.application.dto.command;

import java.util.UUID;

public record CloseAccountCommand(UUID id, long expectedVersion) {}
