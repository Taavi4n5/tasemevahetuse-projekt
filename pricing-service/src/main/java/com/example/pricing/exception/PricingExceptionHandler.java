package com.example.pricing.exception;

import com.example.core.dto.ErrorCode;
import com.example.core.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PricingExceptionHandler {
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse productNotFound(ProductNotFoundException exception) {
        return new ErrorResponse(ErrorCode.PRODUCT_NOT_FOUND, exception.getMessage());
    }
}
