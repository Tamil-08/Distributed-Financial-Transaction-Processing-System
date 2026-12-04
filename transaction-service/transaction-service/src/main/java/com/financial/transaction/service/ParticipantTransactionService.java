
package com.financial.transaction.service;

import com.financial.transaction.dto.PrepareRequest;
import com.financial.transaction.entity.PreparedTransaction;
import com.financial.transaction.repository.AccountRepository;
import com.financial.transaction.repository.PreparedTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ParticipantTransactionService {

    private final AccountRepository accountRepository;
    private final PreparedTransactionRepository preparedRepository;

    public ParticipantTransactionService(
            AccountRepository accountRepository,
            PreparedTransactionRepository preparedRepository) {

        this.accountRepository = accountRepository;
        this.preparedRepository = preparedRepository;
    }

    // PHASE 1: PREPARE
    @Transactional
    public String prepare(PrepareRequest request) {

        if (request == null
                || request.transactionReference() == null
                || request.transactionReference().isBlank()
                || request.fromAccount() == null
                || request.fromAccount().isBlank()
                || request.toAccount() == null
                || request.toAccount().isBlank()
                || request.amount() == null
                || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return "NO";
        }

        if (request.fromAccount().equals(request.toAccount())) {
            return "NO";
        }

        // Idempotency check
        var existing = preparedRepository.findByTransactionReference(
                request.transactionReference());

        if (existing.isPresent()) {

            PreparedTransaction previous = existing.get();

            boolean sameRequest =
                    previous.getFromAccount().equals(request.fromAccount())
                    && previous.getToAccount().equals(request.toAccount())
                    && previous.getAmount().compareTo(request.amount()) == 0;

            if (!sameRequest) {
                return "NO";
            }

            if ("PREPARED".equals(previous.getStatus())) {
                return "YES";
            }

            return "NO";
        }

        // Lock accounts in alphabetical order
        String firstAccount;
        String secondAccount;

        if (request.fromAccount().compareTo(request.toAccount()) < 0) {
            firstAccount = request.fromAccount();
            secondAccount = request.toAccount();
        } else {
            firstAccount = request.toAccount();
            secondAccount = request.fromAccount();
        }

        var first = accountRepository.findByAccountNumberForUpdate(firstAccount);
        var second = accountRepository.findByAccountNumberForUpdate(secondAccount);

        if (first.isEmpty() || second.isEmpty()) {
            return "NO";
        }

        var sender = request.fromAccount().equals(firstAccount)
                ? first.get() : second.get();

        // Check available balance
        if (sender.getAvailableBalance().compareTo(request.amount()) < 0) {
            return "NO";
        }

        // Reserve sender balance
        sender.setReservedBalance(
                sender.getReservedBalance().add(request.amount()));

        accountRepository.save(sender);

        // Save prepared transaction
        PreparedTransaction prepared = new PreparedTransaction();

        prepared.setTransactionReference(request.transactionReference());
        prepared.setFromAccount(request.fromAccount());
        prepared.setToAccount(request.toAccount());
        prepared.setAmount(request.amount());
        prepared.setStatus("PREPARED");
        prepared.setCreatedAt(LocalDateTime.now());

        preparedRepository.save(prepared);

        return "YES";
    }

    // CHECK PARTICIPANT TRANSACTION STATUS
    @Transactional(readOnly = true)
    public String getStatus(String transactionReference) {

        return preparedRepository
                .findByTransactionReference(transactionReference)
                .map(PreparedTransaction::getStatus)
                .orElse("NOT_FOUND");
    }

    // PHASE 2: COMMIT
    @Transactional
    public String commit(String transactionReference) {

        PreparedTransaction prepared = preparedRepository
                .findByTransactionReferenceForUpdate(transactionReference)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Prepared transaction not found"));

        if ("COMMITTED".equals(prepared.getStatus())) {
            return "COMMITTED";
        }

        if ("ABORTED".equals(prepared.getStatus())) {
            return "ABORTED";
        }

        if (!"PREPARED".equals(prepared.getStatus())) {
            throw new IllegalStateException(
                    "Transaction is not in PREPARED state");
        }

        String from = prepared.getFromAccount();
        String to = prepared.getToAccount();

        // Lock accounts in alphabetical order
        String firstAccount = from.compareTo(to) < 0 ? from : to;
        String secondAccount = from.compareTo(to) < 0 ? to : from;

        var first = accountRepository
                .findByAccountNumberForUpdate(firstAccount)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        var second = accountRepository
                .findByAccountNumberForUpdate(secondAccount)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        var sender = from.equals(firstAccount) ? first : second;
        var receiver = to.equals(firstAccount) ? first : second;

        // Complete money transfer
        sender.setBalance(
                sender.getBalance().subtract(prepared.getAmount()));

        sender.setReservedBalance(
                sender.getReservedBalance().subtract(prepared.getAmount()));

        receiver.setBalance(
                receiver.getBalance().add(prepared.getAmount()));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        prepared.setStatus("COMMITTED");
        preparedRepository.save(prepared);

        return "COMMITTED";
    }

    // ABORT TRANSACTION
    @Transactional
    public String abort(String transactionReference) {

        PreparedTransaction prepared = preparedRepository
                .findByTransactionReferenceForUpdate(transactionReference)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Prepared transaction not found"));

        if ("COMMITTED".equals(prepared.getStatus())) {
            return "COMMITTED";
        }

        if ("ABORTED".equals(prepared.getStatus())) {
            return "ABORTED";
        }

        if (!"PREPARED".equals(prepared.getStatus())) {
            throw new IllegalStateException(
                    "Transaction is not in PREPARED state");
        }

        // Lock sender account
        var sender = accountRepository
                .findByAccountNumberForUpdate(prepared.getFromAccount())
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        // Release reserved balance
        sender.setReservedBalance(
                sender.getReservedBalance().subtract(prepared.getAmount()));

        accountRepository.save(sender);

        prepared.setStatus("ABORTED");
        preparedRepository.save(prepared);

        return "ABORTED";
    }
}
