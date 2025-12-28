package com.framl.api.alert;

import com.framl.api.risk.model.RiskEvaluation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private static final Double ALERT_THRESHOLD = 0.7;

    @Transactional
    public void createAlertFromEvaluation(String entityId, RiskEvaluation evaluation) {
        AlertStatus status;
        
        if (evaluation.isSuppressed()) {
            status = AlertStatus.SUPPRESSED;
        } else if (evaluation.score() >= ALERT_THRESHOLD) {
            status = AlertStatus.OPEN;
        } else {
            // No alert needed for low risk / not suppressed
            return;
        }

        AlertEntity alert = AlertEntity.builder()
            .transactionId(evaluation.transactionId())
            .entityId(entityId)
            .riskScore(evaluation.score())
            .status(status)
            .reasonCodes(String.join(",", evaluation.reasonCodes()))
            .suppressionReason(evaluation.suppressionReason())
            .createdAt(OffsetDateTime.now())
            .build();

        AlertEntity saved = alertRepository.save(alert);
        log.info("Alert created with ID: {} and status: {}", saved.getId(), status);
    }
}
