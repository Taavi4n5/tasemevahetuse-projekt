package com.example.pricing.service;

import com.example.core.dto.PricingRequest;
import com.example.core.dto.PricingResponse;
import com.example.pricing.exception.ProductNotFoundException;
import com.example.pricing.repository.ProductRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PricingService {
    private final ProductRepository products;

    public PricingService(ProductRepository products) {
        this.products = products;
    }

    public Mono<PricingResponse> calculate(PricingRequest request) {
        return products.findUnitPrice(request.productId())
                .switchIfEmpty(Mono.error(() -> new ProductNotFoundException(request.productId())))
                .map(price -> calculateTotals(price, request.quantity()));
    }

    private PricingResponse calculateTotals(BigDecimal unitPrice, int quantity) {
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        int percentage = discountPercentage(quantity);
        BigDecimal discount = subtotal.multiply(BigDecimal.valueOf(percentage, 2))
                .setScale(2, RoundingMode.HALF_UP);

        return new PricingResponse(unitPrice, subtotal, percentage, discount, subtotal.subtract(discount), "EUR");
    }

    private int discountPercentage(int quantity) {
        if (quantity >= 10) {
            return 20;
        }
        return quantity >= 5 ? 10 : 0;
    }
}
