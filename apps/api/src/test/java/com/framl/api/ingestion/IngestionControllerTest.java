package com.framl.api.ingestion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.framl.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IngestionController.class)
@Import(GlobalExceptionHandler.class)
public class IngestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IngestionService ingestionService;

    @Test
    public void shouldReturn202WhenTransactionIsValid() throws Exception {
        TransactionRequest request = new TransactionRequest(
            "tx-123",
            "entity-1",
            "entity-2",
            100.0,
            "USD",
            "2025-12-26T12:00:00Z",
            Map.of("note", "test transaction")
        );

        when(ingestionService.ingestTransaction(any(TransactionRequest.class)))
            .thenReturn(new IngestionResponse("tx-123", "RECEIVED"));

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_VALUE)
                .content(objectMapper.writeValueAsString(request))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.transactionId").value("tx-123"))
            .andExpect(jsonPath("$.status").value("RECEIVED"))
            .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    public void shouldReturn400WhenAmountIsNegative() throws Exception {
        TransactionRequest request = new TransactionRequest(
            "tx-124",
            "entity-1",
            "entity-2",
            -50.0,
            "USD",
            null,
            null
        );

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.error.details.amount").exists());
    }

    @Test
    public void shouldReturn400WhenMandatoryFieldsAreMissing() throws Exception {
        TransactionRequest request = new TransactionRequest(
            null,
            null, // missing fromEntityId
            "entity-2",
            100.0,
            null, // missing currency
            null,
            null
        );

        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.error.details.fromEntityId").exists())
            .andExpect(jsonPath("$.error.details.currency").exists());
    }
}
