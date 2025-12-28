package com.framl.api.alert;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "transaction_id", nullable = false)
    private String transactionId;

    @Column(name = "entity_id", nullable = false)
    private String entityId;

    @Column(name = "risk_score", nullable = false)
    private Double riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status;

    @Column(name = "reason_codes")
    private String reasonCodes; // Comma separated

    @Column(name = "suppression_reason")
    private String suppressionReason;

    @Column(name = "sar_narrative", columnDefinition = "TEXT")
    private String sarNarrative;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
}
