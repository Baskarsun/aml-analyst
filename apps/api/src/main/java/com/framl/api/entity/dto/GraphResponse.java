package com.framl.api.entity.dto;

import java.util.List;

public record GraphResponse(
    List<NodeDto> nodes,
    List<EdgeDto> edges
) {}
