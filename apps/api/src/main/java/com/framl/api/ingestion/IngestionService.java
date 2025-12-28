package com.framl.api.ingestion;

import com.framl.api.alert.AlertService;
import com.framl.api.entity.EntityResolutionService;
import com.framl.api.risk.model.RiskEvaluation;
import com.framl.api.risk.service.RiskEngineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

    private final TransactionRepository transactionRepository;
    private final EntityResolutionService entityResolutionService;
    private final RiskEngineService riskEngineService;
    private final AlertService alertService;

    @Transactional
    public IngestionResponse ingestTransaction(TransactionRequest request) {
        log.info("Ingesting transaction: {}", request);

        TransactionEntity entity = TransactionEntity.builder()
            .id(request.id() != null ? UUID.fromString(request.id()) : UUID.randomUUID())
            .fromEntityId(request.fromEntityId())
            .toEntityId(request.toEntityId())
            .amount(request.amount())
            .currency(request.currency())
            .timestamp(request.timestamp() != null ? OffsetDateTime.parse(request.timestamp()) : OffsetDateTime.now())
            .metadata(request.metadata())
            .build();

        TransactionEntity saved = transactionRepository.save(entity);
        log.info("Transaction saved to PostgreSQL with ID: {}", saved.getId());

        // Sync to Neo4j (Epic 2.2)
        entityResolutionService.resolveAndLink(
            request.fromEntityId(),
            request.toEntityId(),
            saved.getId().toString(),
            request.amount(),
            request.currency(),
            saved.getTimestamp()
        );

        // Risk Scoring (Epic 4)
        RiskEvaluation evaluation = riskEngineService.evaluate(request);
        
        // Alert Persistence (Epic 4.5)
        alertService.createAlertFromEvaluation(request.fromEntityId(), evaluation);

        return new IngestionResponse(
            saved.getId().toString(),
            "RECEIVED"
        );
    }
}
