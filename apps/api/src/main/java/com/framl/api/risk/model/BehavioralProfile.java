package com.framl.api.risk.model;

import java.util.List;

public record BehavioralProfile(
    String entityId,
    Double averageTransactionAmount,
    Integer recentTransactionCount,
    List<String> commonCounterparties
) {}
