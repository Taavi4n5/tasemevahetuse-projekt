package com.example.pricing.controller;

import com.example.core.dto.PricingRequest;
import com.example.core.dto.PricingResponse;
import com.example.pricing.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class PricingController {
    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/api/pricing/calculate")
    public Mono<PricingResponse> calculate(@Valid @RequestBody PricingRequest request) {
        return pricingService.calculate(request);
    }
}
