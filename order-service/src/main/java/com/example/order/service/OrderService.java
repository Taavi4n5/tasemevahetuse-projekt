package com.example.order.service;

import com.example.core.dto.PricingRequest;
import com.example.core.dto.PricingResponse;
import com.example.order.client.PricingClient;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class OrderService {
    private final PricingClient pricingClient;

    public OrderService(PricingClient pricingClient) {
        this.pricingClient = pricingClient;
    }

    public Mono<OrderResponse> createOrder(OrderRequest request, String correlationId) {
        PricingRequest pricingRequest = new PricingRequest(request.productId(), request.quantity());
        return pricingClient.calculate(pricingRequest, correlationId)
                .map(pricing -> confirmOrder(request, pricing));
    }

    private OrderResponse confirmOrder(OrderRequest request, PricingResponse pricing) {
        return new OrderResponse(
                UUID.randomUUID(),
                request.productId(),
                request.quantity(),
                pricing.unitPrice(),
                pricing.subtotal(),
                pricing.discountPercentage(),
                pricing.discountAmount(),
                pricing.totalPrice(),
                pricing.currency(),
                "CONFIRMED"
        );
    }
}
