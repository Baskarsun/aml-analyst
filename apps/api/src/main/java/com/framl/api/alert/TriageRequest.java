package com.framl.api.alert;

public record TriageRequest(
    AlertStatus status,
    String notes
) {}
