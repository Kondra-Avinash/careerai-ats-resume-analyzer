package com.careerai.atsanalyzer.dto;

import java.time.Instant;

public record ErrorResponseDto(
        String message,
        String code,
        Instant timestamp
) {
    public static ErrorResponseDto of(String code, String message) {
        return new ErrorResponseDto(message, code, Instant.now());
    }
}
