package com.nexabank.customer.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterCustomerRequest(@Schema(example = "Synthetic Customer", description = "Synthetic name, at most 150 characters")
                                      @NotBlank(message = "Full name is required")
                                      @Size(max = 150, message = "Full name must be at most 150 characters")
                                      String fullName) {}
