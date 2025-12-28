package com.framl.api.entity;

import lombok.*;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;

import java.time.OffsetDateTime;

@RelationshipProperties
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentMoneyRelationship {

    @Id
    @GeneratedValue
    private Long id;

    @TargetNode
    private EntityNode target;

    private String transactionId;
    private Double amount;
    private String currency;
    private OffsetDateTime timestamp;
}
