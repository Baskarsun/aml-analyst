package com.framl.api.risk.service;

import com.framl.api.entity.EntityRepository;
import com.framl.api.ingestion.TransactionRequest;
import com.framl.api.risk.model.SuppressionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class SuppressionService {
    private static final Logger log = LoggerFactory.getLogger(SuppressionService.class);

    private final EntityRepository entityRepository;

    public SuppressionService(EntityRepository entityRepository) {
        this.entityRepository = entityRepository;
    }

    public SuppressionResult checkSuppression(TransactionRequest txn, Double avgAmount) {
        // Pattern 1: Low Value Threshold
        if (txn.amount() < 50.0) {
            log.debug("Suppressing transaction {}: Low value ($<{}})", txn.id(), 50.0);
            return SuppressionResult.suppressed("LOW_VALUE_TRANSACTION");
        }

        // Pattern 2: Trusted Counterparty
        List<String> commonReceivers = entityRepository.findCommonCounterparties(txn.fromEntityId());
        if (commonReceivers.contains(txn.toEntityId())) {
            // Only suppress if it's not a MASSIVE deviation (e.g. < 3x average)
            if (avgAmount != null && txn.amount() < (avgAmount * 3.0)) {
                log.debug("Suppressing transaction {}: Trusted counterparty and within 3x norm", txn.id());
                return SuppressionResult.suppressed("TRUSTED_COUNTERPARTY_NORMAL_RANGE");
            }
        }

        return SuppressionResult.notSuppressed();
    }
}
