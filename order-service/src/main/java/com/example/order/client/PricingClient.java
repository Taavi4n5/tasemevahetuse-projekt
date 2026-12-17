package com.example.order.client;

import com.example.core.constants.HttpHeaders;
import com.example.core.dto.PricingRequest;
import com.example.core.dto.PricingResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class PricingClient {
    private final WebClient webClient;

    public PricingClient(WebClient.Builder builder, @Value("${pricing.base-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public Mono<PricingResponse> calculate(PricingRequest request, String correlationId) {
        return webClient.post()
                .uri("/api/pricing/calculate")
                .header(HttpHeaders.CORRELATION_ID, correlationId)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(PricingResponse.class)
                .timeout(Duration.ofSeconds(3));
    }
}
