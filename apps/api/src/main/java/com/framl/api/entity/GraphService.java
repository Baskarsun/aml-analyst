package com.framl.api.entity;

import com.framl.api.entity.dto.EdgeDto;
import com.framl.api.entity.dto.GraphResponse;
import com.framl.api.entity.dto.NodeDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class GraphService {

    private final EntityRepository entityRepository;

    public GraphResponse getSubGraph(String entityId) {
        log.info("Fetching sub-graph for entity: {}", entityId);
        
        EntityNode root = entityRepository.findById(entityId)
            .orElseThrow(() -> new RuntimeException("Entity not found: " + entityId));

        Map<String, NodeDto> nodesMap = new HashMap<>();
        List<EdgeDto> edges = new ArrayList<>();

        // Add root node
        nodesMap.put(root.getId(), mapToNode(root));

        // Add neighbors and edges
        if (root.getSentMoneyTo() != null) {
            for (SentMoneyRelationship rel : root.getSentMoneyTo()) {
                EntityNode target = rel.getTarget();
                
                if (!nodesMap.containsKey(target.getId())) {
                    nodesMap.put(target.getId(), mapToNode(target));
                }
                
                edges.add(new EdgeDto(
                    rel.getId().toString(),
                    root.getId(),
                    target.getId(),
                    String.format("$%.2f", rel.getAmount()),
                    Map.of("amount", rel.getAmount(), "currency", rel.getCurrency())
                ));
            }
        }

        return new GraphResponse(new ArrayList<>(nodesMap.values()), edges);
    }

    private NodeDto mapToNode(EntityNode entity) {
        Map<String, Object> data = new HashMap<>();
        data.put("label", entity.getLegalName());
        data.put("type", entity.getType());
        data.put("riskScore", entity.getRiskScore());
        data.put("status", entity.getStatus());

        return new NodeDto(
            entity.getId(),
            data,
            Map.of("x", Math.random() * 400, "y", Math.random() * 400) // Simple random layout
        );
    }
}