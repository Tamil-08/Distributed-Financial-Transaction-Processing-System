
package com.financial.transaction.controller;

import com.financial.transaction.dto.PrepareRequest;
import com.financial.transaction.service.ParticipantTransactionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class ParticipantController {

    private final ParticipantTransactionService participantService;

    public ParticipantController(
            ParticipantTransactionService participantService) {

        this.participantService = participantService;
    }

    // PREPARE TRANSACTION
    @PostMapping("/prepare")
    public ResponseEntity<String> prepare(
            @Valid @RequestBody PrepareRequest request) {

        String result = participantService.prepare(request);

        return ResponseEntity.ok(result);
    }

    // CHECK TRANSACTION STATUS
    @GetMapping("/status/{transactionReference}")
    public ResponseEntity<String> getStatus(
            @PathVariable String transactionReference) {

        String status = participantService.getStatus(transactionReference);

        return ResponseEntity.ok(status);
    }

    // COMMIT TRANSACTION
    @PostMapping("/commit/{transactionReference}")
    public ResponseEntity<String> commit(
            @PathVariable String transactionReference) {

        String result = participantService.commit(transactionReference);

        return ResponseEntity.ok(result);
    }

    // ABORT TRANSACTION
    @PostMapping("/abort/{transactionReference}")
    public ResponseEntity<String> abort(
            @PathVariable String transactionReference) {

        String result = participantService.abort(transactionReference);

        return ResponseEntity.ok(result);
    }
}
