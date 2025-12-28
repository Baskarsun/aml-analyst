package com.framl.api.dto;

import java.util.Map;

public record HealthStatus(
    String status,
    Map<String, String> services
) {}
