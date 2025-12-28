package com.framl.api.entity;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EntityResolutionService {

    private final EntityRepository entityRepository;

    @Transactional
    public void resolveAndLink(String fromId, String toId, String transactionId, Double amount, String currency, OffsetDateTime timestamp) {
        log.info("Resolving entities for transaction: {} -> {} ({})", fromId, toId, transactionId);

        EntityNode sender = entityRepository.findById(fromId)
            .orElseGet(() -> {
                log.info("Sender {} not found, creating new node", fromId);
                return EntityNode.builder()
                    .id(fromId)
                    .status("ACTIVE")
                    .riskScore(0.0)
                    .build();
            });

        EntityNode receiver = entityRepository.findById(toId)
            .orElseGet(() -> {
                log.info("Receiver {} not found, creating new node", toId);
                return EntityNode.builder()
                    .id(toId)
                    .status("ACTIVE")
                    .riskScore(0.0)
                    .build();
            });

        SentMoneyRelationship relationship = SentMoneyRelationship.builder()
            .target(receiver)
            .transactionId(transactionId)
            .amount(amount)
            .currency(currency)
            .timestamp(timestamp)
            .build();

        sender.sendsMoneyTo(relationship);
        
        entityRepository.save(sender);
        entityRepository.save(receiver); // Explicit save to ensure receiver exists if new
        
        log.info("Linked {} -> {} in Neo4j with transaction {}", fromId, toId, transactionId);
    }
}
