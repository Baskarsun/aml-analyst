package com.framl.api.ingestion;

import java.time.Instant;

public record IngestionResponse(
    String transactionId,
    String status,
    String timestamp
) {
    public IngestionResponse(String transactionId, String status) {
        this(transactionId, status, Instant.now().toString());
    }
}
