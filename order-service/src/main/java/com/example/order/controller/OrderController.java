package com.example.order.controller;

import com.example.core.constants.HttpHeaders;
import com.example.order.dto.OrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/api/orders")
    public Mono<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            @RequestHeader(HttpHeaders.CORRELATION_ID) String correlationId) {
        return orderService.createOrder(request, correlationId);
    }
}
