package com.framl.api.ingestion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Map;

public record TransactionRequest(
    String id,
    
    @NotBlank(message = "From Entity ID is mandatory")
    String fromEntityId,
    
    @NotBlank(message = "To Entity ID is mandatory")
    String toEntityId,
    
    @NotNull(message = "Amount is mandatory")
    @Positive(message = "Amount must be positive")
    Double amount,
    
    @NotBlank(message = "Currency is mandatory")
    String currency,
    
    String timestamp,
    
    Map<String, Object> metadata
) {}
