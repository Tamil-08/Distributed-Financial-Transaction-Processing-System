
package com.financial.coordinator.service;

import com.financial.coordinator.client.ParticipantClient;
import com.financial.coordinator.client.PrepareOutcome;
import com.financial.coordinator.dto.DistributedTransferRequest;
import com.financial.coordinator.entity.DistributedTransaction;
import com.financial.coordinator.repository.DistributedTransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CoordinatorServiceTest {

    @Mock
    private DistributedTransactionRepository repository;

    @Mock
    private ParticipantClient participantClient;

    @InjectMocks
    private CoordinatorService coordinatorService;

    private DistributedTransferRequest createRequest() {
        return new DistributedTransferRequest(
                "ACC1001",
                "ACC1002",
                new BigDecimal("100.00")
        );
    }

    @Test
    void shouldCompleteTransactionSuccessfully() {

        when(repository.save(any(DistributedTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(participantClient.prepare(
                anyString(), anyString(),
                any(DistributedTransferRequest.class)))
                .thenReturn(PrepareOutcome.YES);

        when(participantClient.commit(anyString(), anyString()))
                .thenReturn(true);

        DistributedTransaction result =
                coordinatorService.startTransaction(createRequest());

        assertEquals("COMMITTED", result.getStatus());
        assertNotNull(result.getTransactionReference());

        verify(participantClient).commit(anyString(), anyString());
    }

    @Test
    void shouldAbortWhenParticipantRejectsPrepare() {

        when(repository.save(any(DistributedTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(participantClient.prepare(
                anyString(), anyString(),
                any(DistributedTransferRequest.class)))
                .thenReturn(PrepareOutcome.NO);

        DistributedTransaction result =
                coordinatorService.startTransaction(createRequest());

        assertEquals("ABORTED", result.getStatus());

        verify(participantClient, never())
                .commit(anyString(), anyString());
    }

    @Test
    void shouldMarkPrepareUnknownWhenResponseIsUnknown() {

        when(repository.save(any(DistributedTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(participantClient.prepare(
                anyString(), anyString(),
                any(DistributedTransferRequest.class)))
                .thenReturn(PrepareOutcome.UNKNOWN);

        DistributedTransaction result =
                coordinatorService.startTransaction(createRequest());

        assertEquals("PREPARE_UNKNOWN", result.getStatus());

        verify(participantClient, never())
                .commit(anyString(), anyString());
    }
}
