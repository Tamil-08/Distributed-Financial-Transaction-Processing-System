package com.financial.coordinator.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DistributedTransferRequest(

        @NotBlank
        String fromAccount,

        @NotBlank
        String toAccount,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount

) {}