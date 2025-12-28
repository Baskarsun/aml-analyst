package com.framl.api.entity;

import com.framl.api.entity.dto.GraphResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/entities")
@RequiredArgsConstructor
@Slf4j
public class GraphController {

    private final GraphService graphService;

    @GetMapping("/{id}/graph")
    public GraphResponse getGraph(@PathVariable String id) {
        log.info("Request for sub-graph of entity: {}", id);
        return graphService.getSubGraph(id);
    }
}
