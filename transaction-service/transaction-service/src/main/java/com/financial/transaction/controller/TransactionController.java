
package com.financial.transaction.controller;

import com.financial.transaction.dto.TransferRequest;
import com.financial.transaction.entity.Transaction;
import com.financial.transaction.service.TransactionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction transfer(@Valid @RequestBody TransferRequest request) {

        return transactionService.transfer(
                request.fromAccount(),
                request.toAccount(),
                request.amount()
        );
    }
}
