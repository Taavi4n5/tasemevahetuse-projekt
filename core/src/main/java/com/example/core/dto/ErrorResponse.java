package com.example.core.dto;

public record ErrorResponse(
        ErrorCode code,
        String message
) {}
