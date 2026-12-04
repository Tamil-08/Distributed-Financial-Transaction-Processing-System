package com.financial.transaction.service;

import com.financial.transaction.entity.Account;
import com.financial.transaction.entity.Transaction;
import com.financial.transaction.repository.AccountRepository;
import com.financial.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction transfer(
            String fromAccount,
            String toAccount,
            BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account sender;
Account receiver;

if (fromAccount.compareTo(toAccount) < 0) {

    sender = accountRepository.findByAccountNumberForUpdate(fromAccount)
            .orElseThrow(() -> new IllegalArgumentException("Sender account not found"));

    receiver = accountRepository.findByAccountNumberForUpdate(toAccount)
            .orElseThrow(() -> new IllegalArgumentException("Receiver account not found"));

} else {

    receiver = accountRepository.findByAccountNumberForUpdate(toAccount)
            .orElseThrow(() -> new IllegalArgumentException("Receiver account not found"));

    sender = accountRepository.findByAccountNumberForUpdate(fromAccount)
            .orElseThrow(() -> new IllegalArgumentException("Sender account not found"));
}

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setStatus("SUCCESS");
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }
}