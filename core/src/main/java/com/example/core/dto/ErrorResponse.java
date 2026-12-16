package com.example.core.dto;

public record ErrorResponse(
        String code,
        String message,
        String correlationId
) {}
