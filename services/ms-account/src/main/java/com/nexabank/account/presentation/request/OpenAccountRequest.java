package com.nexabank.account.presentation.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record OpenAccountRequest(
        @Schema(description = "Logical customer ID from ms-customer")
        @NotNull(message = "Customer ID is required")
        UUID customerId,
        @Schema(example = "USD", description = "3-letter ISO currency code")
        @NotBlank(message = "Currency is required")
        @Size(min = 3, max = 3, message = "Currency must be 3 characters")
        String currency) {}
