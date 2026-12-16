package com.example.core.dto;

import java.math.BigDecimal;

public record PricingResponse(
        BigDecimal unitPrice,
        BigDecimal subtotal,
        int discountPercentage,
        BigDecimal discountAmount,
        BigDecimal totalPrice,
        String currency
) {}
