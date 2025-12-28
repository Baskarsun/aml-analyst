package com.framl.api.narrative;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NarrativeRequest {
    private String alertId;
    private String entityName;
    private Double totalAmount;
    private Integer transactionCount;
    private String reasonCodes;
}
