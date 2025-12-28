package com.framl.api.entity.dto;

import java.util.Map;

public record EdgeDto(
    String id,
    String source,
    String target,
    String label,
    Map<String, Object> data
) {}
