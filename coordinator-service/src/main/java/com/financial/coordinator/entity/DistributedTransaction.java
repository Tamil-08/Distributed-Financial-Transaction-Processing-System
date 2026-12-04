
package com.financial.coordinator.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "distributed_transactions")
public class DistributedTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionReference;

    private String status;

    private LocalDateTime createdAt;

    @Column(length = 4000)
    private String auditTrail;

    public DistributedTransaction() {
    }

    public Long getId() {
        return id;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {

        this.status = status;

        String entry = LocalDateTime.now()
                + " | " + status;

        if (auditTrail == null || auditTrail.isBlank()) {
            auditTrail = entry;
        } else {
            auditTrail += "\n" + entry;
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getAuditTrail() {
        return auditTrail;
    }
}
