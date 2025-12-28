package com.framl.api.risk.service;

import com.framl.api.entity.EntityRepository;
import com.framl.api.ingestion.TransactionRequest;
import com.framl.api.risk.model.SuppressionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuppressionServiceTest {

    @Mock
    private EntityRepository entityRepository;

    private SuppressionService suppressionService;

    @BeforeEach
    void setUp() {
        suppressionService = new SuppressionService(entityRepository);
    }

    @Test
    void shouldSuppressLowValueTransaction() {
        TransactionRequest txn = createTxn(10.0, "receiver-1");
        SuppressionResult result = suppressionService.checkSuppression(txn, 100.0);

        assertTrue(result.suppressed());
        assertTrue(result.reason().contains("LOW_VALUE"));
    }

    @Test
    void shouldSuppressTrustedCounterpartyInNormalRange() {
        // Given: receiver-1 is a common counterparty
        when(entityRepository.findCommonCounterparties("user-1"))
            .thenReturn(Collections.singletonList("receiver-1"));

        // When: Amount is 2x average ($200 vs $100) - still within "3x" range
        TransactionRequest txn = createTxn(200.0, "receiver-1");
        SuppressionResult result = suppressionService.checkSuppression(txn, 100.0);

        assertTrue(result.suppressed());
        assertTrue(result.reason().contains("TRUSTED_COUNTERPARTY"));
    }

    @Test
    void shouldNotSuppressMassiveDeviationEvenIfTrusted() {
        // Given: receiver-1 is trusted
        when(entityRepository.findCommonCounterparties("user-1"))
            .thenReturn(Collections.singletonList("receiver-1"));

        // When: Amount is 5x average ($500 vs $100) - exceeds 3x range
        TransactionRequest txn = createTxn(500.0, "receiver-1");
        SuppressionResult result = suppressionService.checkSuppression(txn, 100.0);

        assertFalse(result.suppressed());
    }

    private TransactionRequest createTxn(Double amount, String toEntityId) {
        return new TransactionRequest(
            "tx-1", "user-1", toEntityId, amount, "USD", OffsetDateTime.now().toString(), new HashMap<>()
        );
    }
}
