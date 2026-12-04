
package com.financial.coordinator.service;

import com.financial.coordinator.client.ParticipantClient;
import com.financial.coordinator.client.PrepareOutcome;
import com.financial.coordinator.dto.DistributedTransferRequest;
import com.financial.coordinator.entity.DistributedTransaction;
import com.financial.coordinator.repository.DistributedTransactionRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CoordinatorService {

    private final DistributedTransactionRepository repository;
    private final ParticipantClient participantClient;

    private static final String TRANSACTION_SERVICE_URL =
            "http://localhost:8082";

    public CoordinatorService(
            DistributedTransactionRepository repository,
            ParticipantClient participantClient) {

        this.repository = repository;
        this.participantClient = participantClient;
    }

    public DistributedTransaction startTransaction(
            DistributedTransferRequest request) {

        DistributedTransaction transaction =
                new DistributedTransaction();

        String reference = UUID.randomUUID().toString();

        transaction.setTransactionReference(reference);
        transaction.setStatus("PREPARING");
        transaction.setCreatedAt(LocalDateTime.now());

        transaction = repository.save(transaction);

        PrepareOutcome outcome = participantClient.prepare(
                TRANSACTION_SERVICE_URL,
                reference,
                request);

        if (outcome == PrepareOutcome.UNKNOWN) {
            transaction.setStatus("PREPARE_UNKNOWN");
            return repository.save(transaction);
        }

        if (outcome == PrepareOutcome.NO) {
            transaction.setStatus("ABORTED");
            return repository.save(transaction);
        }

        transaction.setStatus("COMMITTING");
        repository.save(transaction);

        boolean committed = participantClient.commit(
                TRANSACTION_SERVICE_URL,
                reference);

        transaction.setStatus(
                committed ? "COMMITTED" : "COMMIT_REQUIRED");

        return repository.save(transaction);
    }

   
public DistributedTransaction recoverTransaction(Long id) {

    DistributedTransaction transaction = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Distributed transaction not found"));

    String currentStatus = transaction.getStatus();
    String reference = transaction.getTransactionReference();

    // Recover transactions with a durable commit decision.
    if ("COMMITTING".equals(currentStatus)
            || "COMMIT_REQUIRED".equals(currentStatus)) {

        String participantStatus = participantClient.getStatus(
                TRANSACTION_SERVICE_URL, reference);

        if ("PREPARED".equalsIgnoreCase(participantStatus)) {

            boolean committed = participantClient.commit(
                    TRANSACTION_SERVICE_URL, reference);

            transaction.setStatus(
                    committed ? "COMMITTED" : "COMMIT_REQUIRED");

        } else if ("COMMITTED".equalsIgnoreCase(participantStatus)) {

            transaction.setStatus("COMMITTED");

        } else if ("ABORTED".equalsIgnoreCase(participantStatus)) {

            transaction.setStatus("RECOVERY_CONFLICT");

        } else {

            transaction.setStatus("COMMIT_REQUIRED");
        }

    } else if ("PREPARE_UNKNOWN".equals(currentStatus)) {

        // No durable commit decision exists: never commit here.
        String participantStatus = participantClient.getStatus(
                TRANSACTION_SERVICE_URL, reference);

        if ("PREPARED".equalsIgnoreCase(participantStatus)) {

            boolean aborted = participantClient.abort(
                    TRANSACTION_SERVICE_URL, reference);

            transaction.setStatus(
                    aborted ? "ABORTED" : "PREPARE_UNKNOWN");

        } else if ("ABORTED".equalsIgnoreCase(participantStatus)
                || "NOT_FOUND".equalsIgnoreCase(participantStatus)) {

            transaction.setStatus("ABORTED");

        } else if ("COMMITTED".equalsIgnoreCase(participantStatus)) {

            transaction.setStatus("RECOVERY_CONFLICT");
        }
    }

    return repository.save(transaction);
}

}