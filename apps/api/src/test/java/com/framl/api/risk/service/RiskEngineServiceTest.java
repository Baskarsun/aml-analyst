package com.framl.api.risk.service;

import com.framl.api.entity.EntityRepository;
import com.framl.api.ingestion.TransactionRequest;
import com.framl.api.risk.model.RiskEvaluation;
import com.framl.api.risk.model.SuppressionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskEngineServiceTest {

    @Mock
    private EntityRepository entityRepository;

    @Mock
    private SuppressionService suppressionService;

    private RiskEngineService riskEngineService;

    @BeforeEach
    void setUp() {
        riskEngineService = new RiskEngineService(entityRepository, suppressionService);
    }

    @Test
    void shouldFlagAbnormalAmount() {
        // Given: Average is $100
        when(entityRepository.findAverageTransactionAmount(anyString(), any(OffsetDateTime.class)))
            .thenReturn(100.0);
        when(entityRepository.countRecentTransactions(anyString(), any(OffsetDateTime.class)))
            .thenReturn(2);
        when(suppressionService.checkSuppression(any(), any()))
            .thenReturn(SuppressionResult.notSuppressed());

        // When: Transaction is $500 (5x average)
        TransactionRequest txn = createTxn(500.0);
        RiskEvaluation result = riskEngineService.evaluate(txn);

        // Then: Score should include abnormal amount penalty (+0.5) + base (0.1)
        assertEquals(0.6, result.score(), 0.01);
        assertTrue(result.reasonCodes().contains("ABNORMAL_AMOUNT"));
        assertFalse(result.isSuppressed());
    }

    @Test
    void shouldHandleSuppression() {
        // Given: Suppression logic triggers
        when(entityRepository.findAverageTransactionAmount(anyString(), any(OffsetDateTime.class)))
            .thenReturn(100.0);
        when(entityRepository.countRecentTransactions(anyString(), any(OffsetDateTime.class)))
            .thenReturn(0);
        when(suppressionService.checkSuppression(any(), any()))
            .thenReturn(SuppressionResult.suppressed("LOW_VALUE_TRANSACTION"));

        // When: Transaction is evaluated
        TransactionRequest txn = createTxn(10.0);
        RiskEvaluation result = riskEngineService.evaluate(txn);

        // Then
        assertTrue(result.isSuppressed());
        assertEquals("LOW_VALUE_TRANSACTION", result.suppressionReason());
    }

    private TransactionRequest createTxn(Double amount) {
        return new TransactionRequest(
            "tx-1", "user-1", "user-2", amount, "USD", OffsetDateTime.now().toString(), new HashMap<>()
        );
    }
}
