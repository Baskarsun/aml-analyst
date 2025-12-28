package com.framl.api.ingestion;

import com.framl.api.alert.AlertService;
import com.framl.api.entity.EntityResolutionService;
import com.framl.api.risk.model.RiskEvaluation;
import com.framl.api.risk.service.RiskEngineService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngestionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private EntityResolutionService entityResolutionService;

    @Mock
    private RiskEngineService riskEngineService;

    @Mock
    private AlertService alertService;

    @InjectMocks
    private IngestionService ingestionService;

    @Test
    void shouldSaveToPostgresSyncToNeo4jAndScoreRisk() {
        // Given
        TransactionRequest request = new TransactionRequest(
            UUID.randomUUID().toString(),
            "sender-1",
            "receiver-1",
            100.0,
            "USD",
            OffsetDateTime.now().toString(),
            Map.of("meta", "data")
        );

        TransactionEntity savedEntity = TransactionEntity.builder()
            .id(UUID.fromString(request.id()))
            .fromEntityId(request.fromEntityId())
            .toEntityId(request.toEntityId())
            .amount(request.amount())
            .currency(request.currency())
            .timestamp(OffsetDateTime.parse(request.timestamp()))
            .build();

        RiskEvaluation evaluation = new RiskEvaluation(
            request.id(), 0.1, new ArrayList<>(), false, null, OffsetDateTime.now(), new HashMap<>()
        );

        when(transactionRepository.save(any(TransactionEntity.class))).thenReturn(savedEntity);
        when(riskEngineService.evaluate(any())).thenReturn(evaluation);

        // When
        IngestionResponse response = ingestionService.ingestTransaction(request);

        // Then
        assertThat(response.transactionId()).isEqualTo(request.id());
        assertThat(response.status()).isEqualTo("RECEIVED");

        verify(transactionRepository).save(any(TransactionEntity.class));
        verify(entityResolutionService).resolveAndLink(
            eq(request.fromEntityId()),
            eq(request.toEntityId()),
            eq(request.id()),
            eq(request.amount()),
            eq(request.currency()),
            any(OffsetDateTime.class)
        );
        verify(riskEngineService).evaluate(request);
        verify(alertService).createAlertFromEvaluation(eq(request.fromEntityId()), eq(evaluation));
    }
}
