package com.framl.api.exception;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ApiError(
    ErrorDetails error
) {
    public record ErrorDetails(
        String code,
        String message,
        Map<String, Object> details,
        String timestamp,
        String requestId
    ) {}

    public static ApiError of(String code, String message, Map<String, Object> details) {
        return new ApiError(new ErrorDetails(
            code,
            message,
            details,
            Instant.now().toString(),
            UUID.randomUUID().toString()
        ));
    }
}
