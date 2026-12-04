package com.financial.coordinator.repository;

import com.financial.coordinator.entity.DistributedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistributedTransactionRepository
        extends JpaRepository<DistributedTransaction, Long> {
}