package com.framl.api.risk.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record RiskEvaluation(
    String transactionId,
    Double score,
    List<String> reasonCodes,
    boolean isSuppressed,
    String suppressionReason,
    OffsetDateTime evaluatedAt,
    Map<String, Object> metadata
) {}