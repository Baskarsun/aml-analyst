package com.framl.api.risk.model;

public record SuppressionResult(
    boolean suppressed,
    String reason
) {
    public static SuppressionResult notSuppressed() {
        return new SuppressionResult(false, null);
    }
    
    public static SuppressionResult suppressed(String reason) {
        return new SuppressionResult(true, reason);
    }
}
