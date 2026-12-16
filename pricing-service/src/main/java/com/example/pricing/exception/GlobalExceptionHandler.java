package com.example.pricing.exception;

import com.example.core.constants.HttpHeaders;
import com.example.core.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse productNotFound(ProductNotFoundException exception, ServerHttpRequest request) {
        return new ErrorResponse("PRODUCT_NOT_FOUND", exception.getMessage(), correlationId(request));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse validationFailed(WebExchangeBindException exception, ServerHttpRequest request) {
        if (exception.hasFieldErrors("productId")) {
            return new ErrorResponse("INVALID_PRODUCT_ID", "Product ID is required", correlationId(request));
        }
        return new ErrorResponse("INVALID_QUANTITY", "Quantity must be positive", correlationId(request));
    }

    @ExceptionHandler(ServerWebInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse invalidRequest(ServerHttpRequest request) {
        return new ErrorResponse("INVALID_REQUEST", "Invalid request body", correlationId(request));
    }

    private String correlationId(ServerHttpRequest request) {
        String id = request.getHeaders().getFirst(HttpHeaders.CORRELATION_ID);
        return id != null && id.matches("[a-zA-Z0-9_-]{1,64}") ? id : UUID.randomUUID().toString();
    }
}
