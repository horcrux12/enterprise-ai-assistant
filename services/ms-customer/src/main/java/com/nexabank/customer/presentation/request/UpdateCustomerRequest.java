package com.nexabank.customer.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateCustomerRequest(@Schema(example = "Renamed Synthetic Customer")
                                    @NotBlank(message = "Full name is required")
                                    @Size(max = 150, message = "Full name must be at most 150 characters")
                                    String fullName) {}
