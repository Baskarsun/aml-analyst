package com.framl.api.narrative;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NarrativeServiceTest {

    private final NarrativeService narrativeService = new NarrativeService();

    @Test
    void shouldGenerateTemplateBasedNarrative() {
        NarrativeRequest request = NarrativeRequest.builder()
            .alertId("alert-1")
            .entityName("John Doe")
            .totalAmount(15000.0)
            .transactionCount(5)
            .reasonCodes("HIGH_VELOCITY, ABNORMAL_AMOUNT")
            .build();

        NarrativeResponse response = narrativeService.generateNarrative(request);

        assertEquals("alert-1", response.alertId());
        assertTrue(response.generatedText().contains("John Doe"));
        assertTrue(response.generatedText().contains("$15000.00"));
        assertTrue(response.generatedText().contains("HIGH_VELOCITY"));
    }
}
