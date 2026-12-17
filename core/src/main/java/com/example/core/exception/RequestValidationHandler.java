package com.example.core.exception;

import com.example.core.dto.ErrorCode;
import com.example.core.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class RequestValidationHandler {
    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse validationFailed(WebExchangeBindException exception) {
        if (exception.hasFieldErrors("productId")) {
            return new ErrorResponse(ErrorCode.INVALID_PRODUCT_ID, "Product ID is required");
        }
        return new ErrorResponse(ErrorCode.INVALID_QUANTITY, "Quantity must be positive");
    }

    @ExceptionHandler(ServerWebInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse invalidRequest() {
        return new ErrorResponse(ErrorCode.INVALID_REQUEST, "Invalid request body");
    }
}
