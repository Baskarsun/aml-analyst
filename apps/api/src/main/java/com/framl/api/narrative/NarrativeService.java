package com.framl.api.narrative;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
public class NarrativeService {

    public NarrativeResponse generateNarrative(NarrativeRequest request) {
        log.info("Generating narrative for alert: {}", request.getAlertId());

        // Mock LLM Template
        String template = """
            SUSPICIOUS ACTIVITY REPORT NARRATIVE
            
            1. INTRODUCTION
            On %s, the automated monitoring system flagged entity '%s' for review due to unusual activity patterns characterized by: %s.
            
            2. ACTIVITY DETAILS
            The subject conducted %d transactions totaling $%.2f. This behavior deviates from the established profile for this entity type.
            
            3. CONCLUSION
            Based on the alerts triggered (%s), this activity matches known typologies for potential financial crime. We are filing this report to comply with regulatory requirements and to provide intelligence for further investigation.
            """;

        String generatedText = String.format(
            template,
            LocalDate.now(),
            request.getEntityName(),
            request.getReasonCodes(),
            request.getTransactionCount(),
            request.getTotalAmount(),
            request.getReasonCodes()
        );

        return new NarrativeResponse(request.getAlertId(), generatedText);
    }
}
