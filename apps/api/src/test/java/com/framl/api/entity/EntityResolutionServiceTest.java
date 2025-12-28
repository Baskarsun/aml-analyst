package com.framl.api.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntityResolutionServiceTest {

    @Mock
    private EntityRepository entityRepository;

    @InjectMocks
    private EntityResolutionService entityResolutionService;

    @Test
    void shouldCreateNewNodesAndLinkWhenEntitiesDoNotExist() {
        // Given
        String fromId = "sender-1";
        String toId = "receiver-1";
        String txId = "tx-1";
        Double amount = 100.0;
        String currency = "USD";
        OffsetDateTime timestamp = OffsetDateTime.now();

        when(entityRepository.findById(anyString())).thenReturn(Optional.empty());

        // When
        entityResolutionService.resolveAndLink(fromId, toId, txId, amount, currency, timestamp);

        // Then
        ArgumentCaptor<EntityNode> entityCaptor = ArgumentCaptor.forClass(EntityNode.class);
        verify(entityRepository, times(2)).save(entityCaptor.capture());

        EntityNode savedSender = entityCaptor.getAllValues().stream()
            .filter(e -> e.getId().equals(fromId))
            .findFirst()
            .orElseThrow();

        assertThat(savedSender.getStatus()).isEqualTo("ACTIVE");
        assertThat(savedSender.getSentMoneyTo()).hasSize(1);
        
        SentMoneyRelationship rel = savedSender.getSentMoneyTo().get(0);
        assertThat(rel.getTransactionId()).isEqualTo(txId);
        assertThat(rel.getAmount()).isEqualTo(amount);
        assertThat(rel.getTarget().getId()).isEqualTo(toId);
    }

    @Test
    void shouldUseExistingNodesAndLinkWhenEntitiesExist() {
        // Given
        String fromId = "sender-1";
        String toId = "receiver-1";
        EntityNode existingSender = EntityNode.builder().id(fromId).status("ACTIVE").build();
        EntityNode existingReceiver = EntityNode.builder().id(toId).status("ACTIVE").build();

        when(entityRepository.findById(fromId)).thenReturn(Optional.of(existingSender));
        when(entityRepository.findById(toId)).thenReturn(Optional.of(existingReceiver));

        // When
        entityResolutionService.resolveAndLink(fromId, toId, "tx-1", 100.0, "USD", OffsetDateTime.now());

        // Then
        verify(entityRepository).save(existingSender);
        assertThat(existingSender.getSentMoneyTo()).hasSize(1);
    }
}
