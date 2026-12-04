
package com.financial.coordinator.controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.financial.coordinator.dto.DistributedTransferRequest;
import com.financial.coordinator.entity.DistributedTransaction;
import com.financial.coordinator.service.CoordinatorService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coordinator")
public class CoordinatorController {

    private final CoordinatorService coordinatorService;

    public CoordinatorController(CoordinatorService coordinatorService) {
        this.coordinatorService = coordinatorService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<DistributedTransaction> transfer(
            @Valid @RequestBody DistributedTransferRequest request) {

        DistributedTransaction transaction =
                coordinatorService.startTransaction(request);

        return ResponseEntity.ok(transaction);
    }
    @PostMapping("/recover/{id}")
public ResponseEntity<DistributedTransaction> recover(
        @PathVariable Long id) {

    DistributedTransaction transaction =
            coordinatorService.recoverTransaction(id);

    return ResponseEntity.ok(transaction);
}
}
