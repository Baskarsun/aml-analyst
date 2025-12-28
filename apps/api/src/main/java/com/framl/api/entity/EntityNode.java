package com.framl.api.entity;

import lombok.*;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.HashSet;
import java.util.Set;

@Node("Entity")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityNode {

    @Id
    private String id;

    @Property("legal_name")
    private String legalName;

    @Property("type")
    private String type;

    @Property("status")
    private String status;

    @Property("risk_score")
    private Double riskScore;

    @Builder.Default
    @Relationship(type = "SENT_MONEY", direction = Relationship.Direction.OUTGOING)
    private java.util.List<SentMoneyRelationship> sentMoneyTo = new java.util.ArrayList<>();

    public void sendsMoneyTo(SentMoneyRelationship relationship) {
        if (sentMoneyTo == null) {
            sentMoneyTo = new java.util.ArrayList<>();
        }
        sentMoneyTo.add(relationship);
    }
}
