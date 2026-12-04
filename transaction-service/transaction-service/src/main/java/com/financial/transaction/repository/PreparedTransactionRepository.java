
package com.financial.transaction.repository;

import com.financial.transaction.entity.PreparedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface PreparedTransactionRepository
        extends JpaRepository<PreparedTransaction, Long> {

    Optional<PreparedTransaction> findByTransactionReference(
            String transactionReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PreparedTransaction p WHERE p.transactionReference = :reference")
    Optional<PreparedTransaction> findByTransactionReferenceForUpdate(
            @Param("reference") String transactionReference);
}
