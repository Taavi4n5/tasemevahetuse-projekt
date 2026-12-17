package com.example.order.exception;

import com.example.core.dto.ErrorCode;
import com.example.core.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.concurrent.TimeoutException;

@RestControllerAdvice
public class OrderExceptionHandler {
    @ExceptionHandler(WebClientResponseException.NotFound.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse productNotFound(WebClientResponseException.NotFound exception) {
        return exception.getResponseBodyAs(ErrorResponse.class);
    }

    @ExceptionHandler(WebClientException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse pricingUnavailable() {
        return new ErrorResponse(ErrorCode.PRICING_SERVICE_UNAVAILABLE, "Pricing service is unavailable");
    }

    @ExceptionHandler({TimeoutException.class, WebClientResponseException.GatewayTimeout.class})
    @ResponseStatus(HttpStatus.GATEWAY_TIMEOUT)
    public ErrorResponse pricingTimeout() {
        return new ErrorResponse(ErrorCode.PRICING_SERVICE_TIMEOUT, "Pricing service timed out");
    }
}
