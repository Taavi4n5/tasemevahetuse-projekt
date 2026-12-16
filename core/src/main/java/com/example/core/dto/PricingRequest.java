package com.example.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PricingRequest(
        @NotBlank String productId,
        @NotNull @Positive Integer quantity
) {}
