
package com.financial.coordinator.client;

import com.financial.coordinator.dto.DistributedTransferRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ParticipantClient {

    private final RestClient restClient;

    public ParticipantClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    // PREPARE
    public PrepareOutcome prepare(
            String serviceUrl,
            String transactionReference,
            DistributedTransferRequest request) {

        try {
            String response = restClient.post()
                    .uri(serviceUrl + "/api/transactions/prepare")
                    .body(new PreparePayload(
                            transactionReference,
                            request.fromAccount(),
                            request.toAccount(),
                            request.amount()))
                    .retrieve()
                    .body(String.class);

            if ("YES".equalsIgnoreCase(response)) {
                return PrepareOutcome.YES;
            }

            if ("NO".equalsIgnoreCase(response)) {
                return PrepareOutcome.NO;
            }

            return PrepareOutcome.UNKNOWN;

        } catch (Exception exception) {
            return PrepareOutcome.UNKNOWN;
        }
    }

    // CHECK PARTICIPANT STATUS
    public String getStatus(
            String serviceUrl,
            String transactionReference) {

        try {
            return restClient.get()
                    .uri(serviceUrl + "/api/transactions/status/"
                            + transactionReference)
                    .retrieve()
                    .body(String.class);

        } catch (Exception exception) {
            return "UNKNOWN";
        }
    }

    // COMMIT
    public boolean commit(
            String serviceUrl,
            String transactionReference) {

        try {
            String response = restClient.post()
                    .uri(serviceUrl + "/api/transactions/commit/"
                            + transactionReference)
                    .retrieve()
                    .body(String.class);

            return "COMMITTED".equalsIgnoreCase(response);

        } catch (Exception exception) {
            return false;
        }
    }

    // ABORT
    public boolean abort(
            String serviceUrl,
            String transactionReference) {

        try {
            String response = restClient.post()
                    .uri(serviceUrl + "/api/transactions/abort/"
                            + transactionReference)
                    .retrieve()
                    .body(String.class);

            return "ABORTED".equalsIgnoreCase(response);

        } catch (Exception exception) {
            return false;
        }
    }

    private record PreparePayload(
            String transactionReference,
            String fromAccount,
            String toAccount,
            java.math.BigDecimal amount) {
    }
}
