package com.framl.api.entity.dto;

import java.util.List;
import java.util.Map;

public record NodeDto(
    String id,
    Map<String, Object> data,
    Map<String, Double> position
) {}
