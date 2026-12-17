package com.example.core.filter;

import com.example.core.constants.HttpHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.core.publisher.SignalType;

import java.util.UUID;
import java.util.regex.Pattern;

public class CorrelationIdFilter implements WebFilter {
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);
    private static final Pattern VALID_ID = Pattern.compile("[a-zA-Z0-9_-]{1,64}");

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        var request = exchange.getRequest();
        String id = resolveCorrelationId(request.getHeaders().getFirst(HttpHeaders.CORRELATION_ID));
        ServerWebExchange traced = withCorrelationId(exchange, id);

        log.info("[{}] Incoming {} {}", id, request.getMethod(), request.getPath());
        return chain.filter(traced)
                .doFinally(signal -> logCompletion(traced, id, signal));
    }

    private String resolveCorrelationId(String id) {
        if (id != null && VALID_ID.matcher(id).matches()) {
            return id;
        }
        return UUID.randomUUID().toString();
    }

    private ServerWebExchange withCorrelationId(ServerWebExchange exchange, String id) {
        exchange.getResponse().getHeaders().set(HttpHeaders.CORRELATION_ID, id);
        return exchange.mutate()
                .request(request -> request.header(HttpHeaders.CORRELATION_ID, id))
                .build();
    }

    private void logCompletion(ServerWebExchange exchange, String id, SignalType signal) {
        var statusCode = exchange.getResponse().getStatusCode();
        String status = signal.toString();
        if (statusCode != null) {
            status = Integer.toString(statusCode.value());
        }
        log.info("[{}] Completed status={}", id, status);
    }
}
