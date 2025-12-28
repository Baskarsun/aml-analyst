package com.framl.api.risk.service;

import com.framl.api.entity.EntityRepository;
import com.framl.api.ingestion.TransactionRequest;
import com.framl.api.risk.model.RiskEvaluation;
import com.framl.api.risk.model.SuppressionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class RiskEngineService {
    private static final Logger log = LoggerFactory.getLogger(RiskEngineService.class);

    private final EntityRepository entityRepository;
    private final SuppressionService suppressionService;

    public RiskEngineService(EntityRepository entityRepository, SuppressionService suppressionService) {
        this.entityRepository = entityRepository;
        this.suppressionService = suppressionService;
    }

    public RiskEvaluation evaluate(TransactionRequest txn) {
        log.info("Evaluating risk for transaction: {}", txn.id());

        OffsetDateTime txnTime = parseTimestamp(txn.timestamp());
        
        // 1. Fetch Behavioral Data
        OffsetDateTime thirtyDaysAgo = txnTime.minusDays(30);
        Double averageAmount = entityRepository.findAverageTransactionAmount(txn.fromEntityId(), thirtyDaysAgo);
        
        OffsetDateTime twentyFourHoursAgo = txnTime.minusHours(24);
        Integer recentTxnCount = entityRepository.countRecentTransactions(txn.fromEntityId(), twentyFourHoursAgo);

        if (averageAmount == null) {
            averageAmount = txn.amount();
        }
        if (recentTxnCount == null) {
            recentTxnCount = 0;
        }

        // 2. Apply Risk Rules
        double score = 0.1; 
        List<String> reasonCodes = new ArrayList<>();

        if (recentTxnCount > 10) {
            score += 0.3;
            reasonCodes.add("HIGH_VELOCITY");
        }

        if (txn.amount() > (averageAmount * 2.0)) {
            score += 0.5;
            reasonCodes.add("ABNORMAL_AMOUNT");
        }

        if (txn.amount() >= 9000 && txn.amount() < 10000) {
            score += 0.4;
            reasonCodes.add("STRUCTURING_SUSPECTED");
        }
        
        score = Math.min(score, 1.0);

        // 3. Apply Suppression Logic
        SuppressionResult suppression = suppressionService.checkSuppression(txn, averageAmount);

        log.debug("Risk Score: {}, Suppressed: {}, Reasons: {}", score, suppression.suppressed(), reasonCodes);

        return new RiskEvaluation(
            txn.id(),
            score,
            reasonCodes,
            suppression.suppressed(),
            suppression.reason(),
            OffsetDateTime.now(),
            new HashMap<>()
        );
    }

    private OffsetDateTime parseTimestamp(String timestamp) {
        if (timestamp == null) {
            return OffsetDateTime.now();
        }
        try {
            return OffsetDateTime.parse(timestamp);
        } catch (Exception e) {
            log.warn("Invalid timestamp format: {}. Using now().", timestamp);
            return OffsetDateTime.now();
        }
    }
}
