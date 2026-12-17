package com.example.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        String productId,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal,
        int discountPercentage,
        BigDecimal discountAmount,
        BigDecimal totalPrice,
        String currency,
        String status
) {}
