package com.framl.api.narrative;

import com.framl.api.alert.AlertEntity;
import com.framl.api.alert.AlertRepository;
import com.framl.api.entity.EntityNode;
import com.framl.api.entity.EntityRepository;
import com.framl.api.ingestion.TransactionEntity;
import com.framl.api.ingestion.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/narratives")
@RequiredArgsConstructor
@Slf4j
public class NarrativeController {

    private final NarrativeService narrativeService;
    private final AlertRepository alertRepository;
    private final EntityRepository entityRepository;
    private final TransactionRepository transactionRepository;

    @PostMapping("/draft/{alertId}")
    public NarrativeResponse draftNarrative(@PathVariable UUID alertId) {
        log.info("Drafting narrative for alert: {}", alertId);

        // 1. Fetch Alert
        AlertEntity alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new RuntimeException("Alert not found"));

        // 2. Fetch Entity
        EntityNode entity = entityRepository.findById(alert.getEntityId())
            .orElseThrow(() -> new RuntimeException("Entity not found"));

        // 3. Fetch Triggering Transaction
        TransactionEntity txn = transactionRepository.findById(UUID.fromString(alert.getTransactionId()))
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // 4. Assemble Context
        NarrativeRequest request = NarrativeRequest.builder()
            .alertId(alert.getId().toString())
            .entityName(entity.getLegalName() != null ? entity.getLegalName() : "Unknown Entity")
            .totalAmount(txn.getAmount())
            .transactionCount(1) // Simplified for POC (1 txn trigger)
            .reasonCodes(alert.getReasonCodes())
            .build();

        // 5. Generate
        return narrativeService.generateNarrative(request);
    }

    @PostMapping("/submit")
    public AlertEntity submitNarrative(@RequestBody SubmitNarrativeRequest request) {
        log.info("Submitting SAR for alert: {}", request.getAlertId());

        AlertEntity alert = alertRepository.findById(UUID.fromString(request.getAlertId()))
            .orElseThrow(() -> new RuntimeException("Alert not found"));

        alert.setSarNarrative(request.getFinalText());
        alert.setStatus(com.framl.api.alert.AlertStatus.SAR_FILED);

        return alertRepository.save(alert);
    }
}
